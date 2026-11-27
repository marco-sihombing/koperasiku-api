package com.example.koperasiku_api.loan.service;

import com.example.koperasiku_api.loan.InterestRate;
import com.example.koperasiku_api.loan.dto.InterestRateRequest;
import com.example.koperasiku_api.loan.dto.InterestRateResponse;
import com.example.koperasiku_api.loan.repository.InterestRateRepository;
import com.example.koperasiku_api.loan.repository.LoanRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class InterestRateService {

    private final InterestRateRepository interestRateRepository;
    private final LoanRepository loanRepository;

    @Transactional
    public InterestRateResponse create(InterestRateRequest req) {
        String code = req.code().trim().toUpperCase(Locale.ROOT);

        if (interestRateRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kode suku bunga sudah digunakan");
        }

        InterestRate rate = InterestRate.builder()
                .code(code)
                .name(req.name().trim())
                .rate(req.rate())
                .description(req.description())
                .active(req.active() == null ? Boolean.TRUE : req.active())
                .build();

        return toResponse(interestRateRepository.save(rate));
    }

    @Transactional(readOnly = true)
    public List<InterestRateResponse> getAll() {
        return interestRateRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InterestRateResponse getById(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public InterestRateResponse update(Long id, InterestRateRequest req) {
        InterestRate rate = find(id);
        String code = req.code().trim().toUpperCase(Locale.ROOT);

        if (!rate.getCode().equalsIgnoreCase(code)
                && interestRateRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Kode suku bunga sudah digunakan");
        }

        rate.setCode(code);
        rate.setName(req.name().trim());
        rate.setRate(req.rate());
        rate.setDescription(req.description());
        if (req.active() != null) rate.setActive(req.active());

        return toResponse(interestRateRepository.save(rate));
    }

    @Transactional
    public void toggleActive(Long id, boolean active) {
        InterestRate rate = find(id);
        rate.setActive(active);
        interestRateRepository.save(rate);
    }

    @Transactional
    public void delete(Long id) {
        InterestRate rate = find(id);

        if (loanRepository.existsByInterestRateId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Suku bunga sudah dipakai pada pinjaman, tidak bisa dihapus. Nonaktifkan saja."
            );
        }
        interestRateRepository.delete(rate);
    }

    private InterestRate find(Long id) {
        return interestRateRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Suku bunga tidak ditemukan"));
    }

    private InterestRateResponse toResponse(InterestRate r) {
        return new InterestRateResponse(
                r.getId(), r.getCode(), r.getName(), r.getRate(),
                r.getDescription(), r.getActive(),
                r.getCreatedAt(), r.getUpdatedAt());
    }
}