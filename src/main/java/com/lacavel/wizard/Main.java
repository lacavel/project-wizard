package com.lacavel.wizard;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.jline.reader.EndOfFileException;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.InfoCmp.Capability;

public class Main {

  private static final String USAGE =
      """
      Usage: prjwiz [new|clean]

        new          Generate a Maven project in the current directory (default)
        clean        Forget the saved answers
        -h, --help   Show this help""";

  public static void main(String[] args) {
    if (args.length > 1) {
      System.err.println("Unexpected argument: " + args[1] + "\n\n" + USAGE);
      System.exit(2);
    }
    switch (args.length == 0 ? "new" : args[0].toLowerCase()) {
      case "new" -> System.exit(handleNew());
      case "clean" -> DescriptorManager.deleteDescriptor();
      case "-h", "--help" -> System.out.println(USAGE);
      default -> {
        System.err.println("Unknown command: " + args[0] + "\n\n" + USAGE);
        System.exit(2);
      }
    }
  }

  private static int handleNew() {
    boolean success = false;
    try (Terminal terminal = TerminalBuilder.builder().system(true).build()) {
      terminal.puts(Capability.clear_screen);
      terminal.flush();

      RenderingUtils.boxFit(
          terminal,
          new String[] {
            RenderingUtils.stylizeString(
                "Project Wizard for Maven".toUpperCase(), null)
          });

      Prompter prompter = new Prompter(terminal);
      final Descriptor descriptor = prepareDescriptor(prompter);
      RenderingUtils.boxFit(
          terminal,
          new String[] {
            RenderingUtils.stylizeString("Project configuration summary".toUpperCase(), null),
            "Artifact ID: " + RenderingUtils.stylizeString(descriptor.artifactId(), null),
            "Group ID: " + RenderingUtils.stylizeString(descriptor.groupId(), null),
            "Developer ID: " + RenderingUtils.stylizeString(descriptor.developerId(), null),
            "Main class: " + RenderingUtils.stylizeString(descriptor.mainClass(), null),
            "Java Version: "
                + RenderingUtils.stylizeString(String.valueOf(descriptor.javaVersion()), null),
            "Integrate with Git: "
                + RenderingUtils.stylizeString(String.valueOf(descriptor.integrateWithGit()), null),
            "Include JAR plugin: "
                + RenderingUtils.stylizeString(String.valueOf(descriptor.includeJar()), null),
            "Include Fat JAR plugin: "
                + RenderingUtils.stylizeString(String.valueOf(descriptor.includeFatJar()), null),
            "Include Javadoc plugin: "
                + RenderingUtils.stylizeString(String.valueOf(descriptor.includeJavaDoc()), null)
          });

      if (prompter.promptForBoolean("Do you wish to proceed?", true)) {

        Path targetPath =
            Paths.get(System.getProperty("user.dir")).resolve(descriptor.artifactId());
        ProjectGenerator generator = new ProjectGenerator(descriptor, targetPath);

        success =
            generator.generateStructure()
                && generator.generateDescriptor()
                && generator.generateEntryPoint();

        if (success) {
          terminal
              .writer()
              .println(
                  "Project generated successfully at: "
                      + RenderingUtils.stylizeString(targetPath.toString(), null));
          DescriptorManager.saveDescriptor(descriptor);
        } else terminal.writer().println("Project generation failed.");

      } else terminal.writer().println("Project generation aborted.");
      terminal.close();

    } catch (UserInterruptException | EndOfFileException e) {
      System.err.println("\nProject generation aborted.");
      return 130;
    } catch (IOException e) {
      System.err.println("Could not open the terminal: " + e.getMessage());
    }
    return success ? 0 : 1;
  }

  private static Descriptor prepareDescriptor(Prompter prompter) {
    Descriptor descriptor = DescriptorManager.loadDescriptor();

    String artifactId, groupId;
    artifactId = prompter.promptForString("Enter Artifact ID", null);
    groupId = prompter.promptForGroupId("Enter Group ID", descriptor.groupId());

    return new Descriptor(
        artifactId,
        groupId,
        prompter.promptForString("Enter Developer ID", Utils.getLastWord(groupId)),
        Utils.setToUppercase(
            prompter.promptForString(
                "Enter Main class",
                descriptor.mainClass() != null
                    ? descriptor.mainClass()
                    : Utils.setToUppercase(Utils.getLastWord(artifactId)))),
        prompter.promptForJavaVersion(descriptor.javaVersion()),
        prompter.promptForBoolean("Integrate with Git?", descriptor.integrateWithGit()),
        prompter.promptForBoolean("Include JAR plugin?", descriptor.includeJar()),
        prompter.promptForBoolean("Include Fat JAR plugin?", descriptor.includeFatJar()),
        prompter.promptForBoolean("Include Javadoc plugin?", descriptor.includeJavaDoc()));
  }
}
