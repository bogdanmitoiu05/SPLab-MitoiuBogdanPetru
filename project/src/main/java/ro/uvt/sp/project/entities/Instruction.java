package ro.uvt.sp.project.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class Instruction extends Component {

    @Column(length = 2000)
    private String text;

    public Instruction() {
    }

    public Instruction(String text) {
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @Override
    public void print() {
        System.out.println("      Instruction: " + (text != null ? text : ""));
    }
}
