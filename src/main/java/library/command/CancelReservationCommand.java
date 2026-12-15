package library.command;

import library.model.LibraryItem;
import library.model.Member;
import library.service.LendingService;
import library.service.ReleaseReceipt;

public class CancelReservationCommand implements LibraryCommand {
    private final LendingService service;
    private final Member member;
    private final LibraryItem item;
    private ReleaseReceipt receipt;

    public CancelReservationCommand(LendingService service, Member member, LibraryItem item) {
        this.service = service;
        this.member = member;
        this.item = item;
    }

    @Override
    public String execute() {
        receipt = service.cancel(member, item);
        return "Cancelled the reservation of " + item.title() + ".";
    }

    @Override
    public void undo() {
        service.undoRelease(receipt);
    }

    @Override
    public String label() {
        return "cancel reservation of " + item.title();
    }
}
