package library.command;

import library.decorator.LoanPlan;
import library.model.LibraryItem;
import library.model.Member;
import library.service.BorrowReceipt;
import library.service.LendingService;

public class BorrowCommand implements LibraryCommand {
    private final LendingService service;
    private final Member member;
    private final LibraryItem item;
    private final LoanPlan plan;
    private BorrowReceipt receipt;

    public BorrowCommand(LendingService service, Member member, LibraryItem item, LoanPlan plan) {
        this.service = service;
        this.member = member;
        this.item = item;
        this.plan = plan;
    }

    @Override
    public String execute() {
        receipt = service.borrow(member, item, plan);
        return "Borrowed " + item.title() + " (" + plan.description() + "), fee "
                + LendingService.money(plan.feeCents()) + ", due " + receipt.record().dueDate() + ".";
    }

    @Override
    public void undo() {
        service.undoBorrow(receipt);
    }

    @Override
    public String label() {
        return "borrow " + item.title();
    }
}
