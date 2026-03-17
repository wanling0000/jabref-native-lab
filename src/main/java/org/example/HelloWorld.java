package org.example;

import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.revwalk.RevCommit;

public class HelloWorld {
    public static void main(String[] args) throws Exception {
        System.out.println("Round7 JGit test");

        Path repoDir = Path.of("build", "round7-repo");
        Files.createDirectories(repoDir);

        Git git = Git.init().setDirectory(repoDir.toFile()).call();

        Path readme = repoDir.resolve("README.txt");
        Files.writeString(readme, "Hello from JGit native-image test\n");

        git.add().addFilepattern("README.txt").call();
        RevCommit commit = git.commit().setMessage("Initial commit").call();

        System.out.println("Created repo: " + repoDir);
        System.out.println("Commit: " + commit.getFullMessage());

        git.close();
    }
}