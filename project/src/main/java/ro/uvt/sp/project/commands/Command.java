package ro.uvt.sp.project.commands;

@FunctionalInterface
public interface Command<R> {
    R execute(CommandContext context);
}
