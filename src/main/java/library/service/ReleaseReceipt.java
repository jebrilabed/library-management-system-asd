package library.service;

import library.model.Charge;
import library.model.LoanRecord;
import library.model.LoanState;

/** What a return or cancellation changed. {@code promoted} is null if nobody was waiting. */
public record ReleaseReceipt(LoanRecord record, LoanState previousState, Charge fine, LoanRecord promoted) {
}
