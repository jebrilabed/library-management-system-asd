package library.command;

import library.model.LibraryItem;
import library.model.Member;
import library.service.LendingService;
import library.service.ReleaseReceipt;

public class ReturnCommand implements LibraryCommand {
    private final LendingService service;
    private final Member member;
    private final LibraryItem item;
    private ReleaseReceipt receipt;

    public ReturnCommand(LendingService service, Member member, LibraryItem item) {
        this.service = service;
        this.member = member;
        this.item = item;
    }

    @Override
    public String execute() {
        receipt = service.giveBack(member, item);
        return "Returned " + item.title() + ", fine " + LendingService.money(receipt.fine().cents()) + ".";
    }

    @Override
    public void undo() {
        service.undoRelease(receipt);
    }

    @Override
    public String label() {
        return "return " + item.title();
    }
}
