package org.example.speechtotext.main;

import edu.cmu.sphinx.api.Configuration;
import edu.cmu.sphinx.api.StreamSpeechRecognizer;

import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class Main extends JFrame {
    private JButton recordButton;
    private JTextArea outputTextArea;

    private boolean isRecording = false;

    private TargetDataLine microphone;

    private File audioFile = new File("user_audio.wav");


    public Main() {
        setTitle("Offline Speech to Text (Sphinx4)");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        recordButton = new JButton("🎤 Start Recording");
        outputTextArea = new JTextArea();
        outputTextArea.setEditable(false);

        add(recordButton, BorderLayout.NORTH);
        add(new JScrollPane(outputTextArea), BorderLayout.CENTER);

        recordButton.addActionListener(e -> {
            if (!isRecording) {
                startRecording();
            } else {
                stopRecording();
                convertAudioToText();
            }
        });

        setVisible(true);
    }


    private void startRecording() {
        try {
            AudioFormat format = new AudioFormat(16000, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
            microphone = (TargetDataLine) AudioSystem.getLine(info);
            microphone.open(format);
            microphone.start();

            isRecording = true;
            recordButton.setText("⛔ Stop Recording");

            new Thread(() -> {
                try (AudioInputStream ais = new AudioInputStream(microphone)) {
                    AudioSystem.write(ais, AudioFileFormat.Type.WAVE, audioFile);
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }).start();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void stopRecording() {
        isRecording = false;
        recordButton.setText("🎤 Start Recording");
        microphone.stop();
        microphone.close();
    }


    private void convertAudioToText() {
        outputTextArea.append("\n[Processing audio...]\n");

        new Thread(() -> {
            try {
                Configuration config = new Configuration();

                // Use default English model
                config.setAcousticModelPath("resource:/edu/cmu/sphinx/models/en-us/en-us");
                config.setDictionaryPath("resource:/edu/cmu/sphinx/models/en-us/cmudict-en-us.dict");
                config.setLanguageModelPath("resource:/edu/cmu/sphinx/models/en-us/en-us.lm.bin");

                StreamSpeechRecognizer recognizer = new StreamSpeechRecognizer(config);
                recognizer.startRecognition(new FileInputStream(audioFile));

                String resultText = "";

                var result = recognizer.getResult();
                while (result != null) {
                    resultText += result.getHypothesis() + " ";
                    result = recognizer.getResult();
                }

                recognizer.stopRecognition();

                final String finalText = resultText.trim();

                SwingUtilities.invokeLater(() -> {
                    outputTextArea.append("\nRecognized: " + finalText + "\n");
                });

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

}
