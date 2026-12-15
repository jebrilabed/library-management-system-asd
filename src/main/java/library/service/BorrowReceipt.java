package library.service;

import library.model.Charge;
import library.model.LoanRecord;

/** What a borrow changed, kept so that it can be undone. */
public record BorrowReceipt(LoanRecord record, Charge fee, boolean wasReserved) {
}
