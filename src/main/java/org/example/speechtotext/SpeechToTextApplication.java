package org.example.speechtotext;

import org.example.speechtotext.main.Main;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import javax.swing.*;

@SpringBootApplication
public class SpeechToTextApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpeechToTextApplication.class, args);

        SwingUtilities.invokeLater(Main::new);
    }

}
