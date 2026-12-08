package ro.uvt.sp.project.commands;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class TransactionalCommandExecutor implements CommandExecutor {

    private final CommandContext context;

    public TransactionalCommandExecutor(CommandContext context) {
        this.context = context;
    }

    @Override
    @Transactional
    public <R> R execute(Command<R> command) {
        Objects.requireNonNull(command, "Command must not be null");
        return command.execute(context);
    }
}
