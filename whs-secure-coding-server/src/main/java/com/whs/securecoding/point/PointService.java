package com.whs.securecoding.point;

import com.whs.securecoding.point.dto.TransferRequest;
import com.whs.securecoding.user.User;
import com.whs.securecoding.user.UserRepository;
import com.whs.securecoding.user.UserStatus;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PointService {

    private final UserRepository userRepository;
    private final PointTransactionRepository pointTransactionRepository;

    public PointService(UserRepository userRepository, PointTransactionRepository pointTransactionRepository) {
        this.userRepository = userRepository;
        this.pointTransactionRepository = pointTransactionRepository;
    }

    /**
     * Locks both rows in ascending id order (never id order matching request
     * order) so two transfers between the same pair of users can never
     * deadlock against each other.
     */
    @Transactional
    public PointTransaction transfer(Long senderId, TransferRequest request) {
        Long receiverId = request.toUserId();
        if (senderId.equals(receiverId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "자기 자신에게는 송금할 수 없습니다");
        }

        boolean senderLocksFirst = senderId < receiverId;
        Long firstLockId = senderLocksFirst ? senderId : receiverId;
        Long secondLockId = senderLocksFirst ? receiverId : senderId;
        User firstLocked = userRepository.findByIdForUpdate(firstLockId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        User secondLocked = userRepository.findByIdForUpdate(secondLockId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "상대방을 찾을 수 없습니다"));

        User sender = senderLocksFirst ? firstLocked : secondLocked;
        User receiver = senderLocksFirst ? secondLocked : firstLocked;

        requireActive(sender, "본인 계정이 이용 제한 상태입니다");
        requireActive(receiver, "상대방 계정이 이용 제한 상태입니다");

        if (sender.getPoints() < request.amount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "포인트 잔액이 부족합니다");
        }

        sender.setPoints(sender.getPoints() - request.amount());
        receiver.setPoints(receiver.getPoints() + request.amount());

        return pointTransactionRepository.save(PointTransaction.builder()
                .type(PointTransactionType.TRANSFER)
                .fromUserId(sender.getId())
                .toUserId(receiver.getId())
                .amount(request.amount())
                .balanceAfter(sender.getPoints())
                .build());
    }

    @Transactional
    public PointTransaction adminCharge(Long targetUserId, int amount) {
        User target = userRepository.findByIdForUpdate(targetUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        target.setPoints(target.getPoints() + amount);
        return pointTransactionRepository.save(PointTransaction.builder()
                .type(PointTransactionType.ADMIN_CHARGE)
                .toUserId(target.getId())
                .amount(amount)
                .balanceAfter(target.getPoints())
                .build());
    }

    @Transactional
    public PointTransaction adminDeduct(Long targetUserId, int amount) {
        User target = userRepository.findByIdForUpdate(targetUserId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (target.getPoints() < amount) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "차감할 포인트가 잔액보다 많습니다");
        }
        target.setPoints(target.getPoints() - amount);
        return pointTransactionRepository.save(PointTransaction.builder()
                .type(PointTransactionType.ADMIN_DEDUCT)
                .fromUserId(target.getId())
                .amount(amount)
                .balanceAfter(target.getPoints())
                .build());
    }

    private void requireActive(User user, String message) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, message);
        }
    }
}
