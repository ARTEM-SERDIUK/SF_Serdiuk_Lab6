package com.example.lab6.service;

import com.example.lab6.config.AppConfig.UrlGenerator;
import com.example.lab6.dto.*;
import com.example.lab6.exception.ResourceNotFoundException;
import com.example.lab6.model.Candidate;
import com.example.lab6.model.Poll;
import com.example.lab6.model.Vote;
import com.example.lab6.model.VoteReceipt;
import com.example.lab6.repository.PollRepository;
import com.example.lab6.repository.VoteRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

@Service
public class PollService {

    private final PollRepository pollRepository;
    private final VoteRepository voteRepository;
    private UrlGenerator urlGenerator;

    @Autowired
    private ObjectProvider<VoteReceipt> receiptProvider;

    @Autowired
    public PollService(PollRepository pollRepository, VoteRepository voteRepository) {
        this.pollRepository = pollRepository;
        this.voteRepository = voteRepository;
    }

    @Autowired
    public void setUrlGenerator(UrlGenerator urlGenerator) {
        this.urlGenerator = urlGenerator;
    }

    @Transactional(readOnly = true)
    public Collection<Poll> getAllPolls() {
        return pollRepository.findAllByOrderByIdAsc();
    }

    @Transactional(readOnly = true)
    public Poll getPoll(Long id) {
        return pollRepository.findById(id).orElse(null);
    }

    @Transactional
    public Poll createPoll(String title, String ownerName, String candidatesCsv) {
        List<String> names = Arrays.asList(candidatesCsv.split(","));
        Poll poll = new Poll();
        poll.setTitle(title.trim());
        poll.setOwnerName(ownerName.trim());
        poll.setActive(true);
        addCandidatesToPoll(poll, names);
        return pollRepository.save(poll);
    }

    @Transactional
    public String vote(Long pollId, Long candidateId, String voterName) {
        Poll poll = pollRepository.findById(pollId).orElse(null);
        if (poll == null) return "Голосування не знайдено.";
        if (!poll.isActive()) return "Помилка: голосування вже зупинено!";
        if (voterName == null || voterName.isBlank()) return "Введіть ваше ім'я!";

        String cleanName = voterName.trim();
        if (voteRepository.existsByPollIdAndVoterNameIgnoreCase(pollId, cleanName)) {
            return "Помилка: користувач '" + cleanName + "' вже голосував у цьому опитуванні!";
        }

        Candidate chosen = poll.getCandidates().stream()
                .filter(c -> c.getId().equals(candidateId))
                .findFirst()
                .orElse(null);
        if (chosen == null) {
            return "Претендента не знайдено.";
        }

        voteRepository.save(new Vote(poll, chosen, cleanName));
        chosen.incrementVotes();

        VoteReceipt receipt = receiptProvider.getObject();
        return "Голос зараховано! " + receipt.getInfo(cleanName, chosen.getName());
    }

    @Transactional
    public void togglePollStatus(Long pollId) {
        pollRepository.findById(pollId).ifPresent(poll -> poll.setActive(!poll.isActive()));
    }

    public String getVoteUrl(Long pollId) {
        return urlGenerator.getVoteUrl(pollId);
    }

    public String getResultsUrl(Long pollId) {
        return urlGenerator.getResultsUrl(pollId);
    }

    @Transactional(readOnly = true)
    public Poll getPollOrThrow(Long id) {
        return pollRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Голосування з id=" + id + " не знайдено"));
    }

    @Transactional(readOnly = true)
    public PagedResponse<PollResponse> findPollsFiltered(Boolean active, String ownerName, String titleQuery, int page, int size) {
        if (page < 0 || size <= 0) {
            throw new IllegalArgumentException("page має бути >= 0, а size > 0");
        }

        String ownerParam = (ownerName != null) ? ownerName.trim() : "";
        String titlePattern = (titleQuery != null && !titleQuery.isBlank())
                ? "%" + titleQuery.trim() + "%"
                : "";

        List<Poll> polls;
        if (Boolean.TRUE.equals(active) && !ownerParam.isEmpty() && titlePattern.isEmpty()) {
            polls = pollRepository.findActiveByOwnerNamed(ownerParam);
        } else {
            polls = pollRepository.searchByCriteria(active, ownerParam, titlePattern);
        }

        List<PollResponse> filtered = polls.stream()
                .map(PollResponse::from)
                .toList();

        long totalElements = filtered.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());

        return new PagedResponse<>(filtered.subList(fromIndex, toIndex), page, size, totalElements, totalPages);
    }

    @Transactional
    public PollResponse createPollRest(PollRequest request) {
        Poll poll = new Poll();
        poll.setTitle(request.title().trim());
        poll.setOwnerName(request.ownerName().trim());
        poll.setActive(request.active() != null ? request.active() : true);
        addCandidatesToPoll(poll, request.candidates());

        Poll saved = pollRepository.save(poll);
        return PollResponse.from(saved);
    }

    @Transactional
    public PollResponse updatePollFull(Long id, PollRequest request) {
        Poll poll = getPollOrThrow(id);
        poll.setTitle(request.title().trim());
        poll.setOwnerName(request.ownerName().trim());
        poll.setActive(request.active() != null ? request.active() : true);

        poll.clearCandidates();
        addCandidatesToPoll(poll, request.candidates());

        return PollResponse.from(pollRepository.save(poll));
    }

    @Transactional
    public void deletePoll(Long id) {
        Poll poll = getPollOrThrow(id);
        pollRepository.delete(poll);
    }

    @Transactional
    public PollResponse applyMergePatch(Long id, PollMergePatchRequest patch) {
        Poll poll = getPollOrThrow(id);
        if (patch.title() != null) {
            if (patch.title().isBlank()) throw new IllegalArgumentException("Назва не може бути порожньою");
            poll.setTitle(patch.title().trim());
        }
        if (patch.ownerName() != null) {
            if (patch.ownerName().isBlank()) throw new IllegalArgumentException("Ім'я автора не може бути порожнім");
            poll.setOwnerName(patch.ownerName().trim());
        }
        if (patch.active() != null) {
            poll.setActive(patch.active());
        }
        return PollResponse.from(poll);
    }

    @Transactional
    public PollResponse applyJsonPatch(Long id, List<JsonPatchOperation> operations) {
        Poll poll = getPollOrThrow(id);
        if (operations == null || operations.isEmpty()) {
            throw new IllegalArgumentException("Список операцій порожній");
        }

        for (JsonPatchOperation op : operations) {
            String operation = op.op().toLowerCase();
            String path = op.path();

            switch (operation) {
                case "replace" -> applyReplace(poll, path, op.value());
                case "test" -> applyTest(poll, path, op.value());
                case "remove" -> {
                    if ("/ownerName".equals(path)) {
                        poll.setOwnerName("Анонім");
                    } else {
                        throw new IllegalArgumentException("Поле " + path + " не можна видалити");
                    }
                }
                default -> throw new IllegalArgumentException("Невідома операція: " + op.op());
            }
        }
        return PollResponse.from(poll);
    }

    private void applyReplace(Poll poll, String path, Object value) {
        if (value == null) throw new IllegalArgumentException("Для replace потрібне поле value");
        switch (path) {
            case "/title" -> {
                String str = value.toString().trim();
                if (str.isEmpty()) throw new IllegalArgumentException("Назва не може бути порожньою");
                poll.setTitle(str);
            }
            case "/ownerName" -> {
                String str = value.toString().trim();
                if (str.isEmpty()) throw new IllegalArgumentException("Ім'я автора не може бути порожнім");
                poll.setOwnerName(str);
            }
            case "/active" -> {
                if (value instanceof Boolean b) {
                    poll.setActive(b);
                } else if ("true".equalsIgnoreCase(value.toString()) || "false".equalsIgnoreCase(value.toString())) {
                    poll.setActive(Boolean.parseBoolean(value.toString()));
                } else {
                    throw new IllegalArgumentException("Для /active треба true або false");
                }
            }
            default -> throw new IllegalArgumentException("Невідомий шлях: " + path);
        }
    }

    private void applyTest(Poll poll, String path, Object value) {
        Object actual = switch (path) {
            case "/title" -> poll.getTitle();
            case "/ownerName" -> poll.getOwnerName();
            case "/active" -> poll.isActive();
            default -> throw new IllegalArgumentException("Невідомий шлях: " + path);
        };
        if (value == null || !actual.toString().equals(value.toString())) {
            throw new IllegalArgumentException("Перевірка test не пройшла для " + path);
        }
    }

    @Transactional
    public String voteRest(Long pollId, VoteRequest request) {
        Poll poll = getPollOrThrow(pollId);
        if (!poll.isActive()) {
            throw new IllegalArgumentException("Голосування вже закрито");
        }
        String cleanName = request.voterName().trim();
        if (voteRepository.existsByPollIdAndVoterNameIgnoreCase(pollId, cleanName)) {
            throw new IllegalArgumentException("Користувач '" + cleanName + "' вже голосував");
        }

        Candidate chosen = poll.getCandidates().stream()
                .filter(c -> c.getId().equals(request.candidateId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Кандидата з id=" + request.candidateId() + " у цьому опитуванні не знайдено"));

        voteRepository.save(new Vote(poll, chosen, cleanName));
        chosen.incrementVotes();

        VoteReceipt receipt = receiptProvider.getObject();
        return receipt.getInfo(cleanName, chosen.getName());
    }

    private void addCandidatesToPoll(Poll poll, List<String> candidateNames) {
        if (candidateNames == null) return;
        for (String raw : candidateNames) {
            if (raw != null && !raw.isBlank()) {
                poll.addCandidate(new Candidate(raw.trim()));
            }
        }
    }
}