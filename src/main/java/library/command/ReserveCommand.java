package library.command;

import library.model.LibraryItem;
import library.model.LoanRecord;
import library.model.Member;
import library.service.LendingService;

public class ReserveCommand implements LibraryCommand {
    private final LendingService service;
    private final Member member;
    private final LibraryItem item;
    private LoanRecord record;

    public ReserveCommand(LendingService service, Member member, LibraryItem item) {
        this.service = service;
        this.member = member;
        this.item = item;
    }

    @Override
    public String execute() {
        record = service.reserve(member, item);
        return "Reserved " + item.title() + ".";
    }

    @Override
    public void undo() {
        service.undoReserve(record);
    }

    @Override
    public String label() {
        return "reserve " + item.title();
    }
}
