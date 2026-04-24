package library.service;

import library.dto.AdminFineDTO;
import library.model.Fine;
import library.repository.FineRepository;

import java.util.List;

public class FineService {
    private FineRepository fineRepository = new FineRepository();

    public List<Fine> getFinesByMemberId(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        return fineRepository.getFinesByMemberId(memberId);
    }

    public boolean hasPendingFines(int memberId) {
        if (memberId <= 0) {
            throw new IllegalArgumentException("Ogiltigt memberId.");
        }

        return fineRepository.hasPendingFinesByMemberId(memberId);
    }
    public List<AdminFineDTO> getAllFines() {
        return fineRepository.getAllFines();
    }
}