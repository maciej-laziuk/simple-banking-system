package service;

import model.Account;

import java.util.List;

public class TimeSimulator {

    public void advanceByMonths(List<Account> accounts, int months) {
        for (int i = 0; i < months; i++) {
            for (Account account : accounts) {
                if (account instanceof InterestBearing) {
                    ((InterestBearing) account).applyPeriod();
                }
            }
        }
    }
}