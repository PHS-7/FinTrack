package model;

import java.time.LocalDate;

public class TransacaoMensal extends Transaction {

    public TransacaoMensal() {
        super();
    }

    public TransacaoMensal(String description, double value, boolean revenue, LocalDate date) {
        super(description, value, revenue, date);
    }
}