package com.aymen.tp4cqrs.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.aymen.tp4cqrs.common.enums.AccountStatus;

/** Fait : le statut du compte est passé à BLOCKED (statut terminal). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountBlockedEvent {
    private String accountId;
    private AccountStatus status;
}
