package ro.uvt.sp.project.commands;

public interface CommandExecutor {
    <R> R execute(Command<R> command);
}
