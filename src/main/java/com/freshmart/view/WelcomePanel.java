package com.freshmart.view;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;

public class WelcomePanel extends JPanel {

    private final MainFrame mainFrame;

    public WelcomePanel(MainFrame mainFrame) {

        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(GUITheme.BACKGROUND);

        initializeComponents();
    }

    private void initializeComponents() {

        add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridy = 0;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;

        constraints.gridx = 0;
        constraints.weightx = 0.60;

        content.add(
                createIntroductionPanel(),
                constraints
        );

        constraints.gridx = 1;
        constraints.weightx = 0.40;

        content.add(
                createNavigationPanel(),
                constraints
        );

        add(content, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(GUITheme.PRIMARY_DARK);

        header.setBorder(
                new EmptyBorder(20, 35, 20, 35));

        JLabel brand =
                UIComponents.createTitle("FreshMart");

        brand.setForeground(GUITheme.WHITE);

        JLabel subtitle = UIComponents.createLabel(
                "Grocery Delivery System");

        subtitle.setForeground(GUITheme.WHITE);

        header.add(brand, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);

        return header;
    }

    private JPanel createIntroductionPanel() {

        BackgroundPanel panel = new BackgroundPanel();

        panel.setLayout(new GridBagLayout());

        JPanel content = new JPanel();

        content.setOpaque(false);

        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("FreshMart");

        brand.setFont(
                new Font("SansSerif", Font.BOLD, 48));

        brand.setForeground(GUITheme.PRIMARY_DARK);

        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel(
                "<html>Fresh groceries,<br>"
                        + "delivered to your door.</html>");

        heading.setFont(
                new Font("SansSerif", Font.BOLD, 30));

        heading.setForeground(GUITheme.PRIMARY_DARK);

        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = UIComponents.createLabel(
                "<html>Enjoy a convenient grocery shopping "
                        + "experience<br>"
                        + "from the comfort of your home.</html>");

        description.setFont(
                new Font("SansSerif", Font.PLAIN, 15));

        description.setAlignmentX(
                Component.LEFT_ALIGNMENT);

        content.add(brand);
        content.add(Box.createVerticalStrut(24));

        content.add(heading);
        content.add(Box.createVerticalStrut(20));

        content.add(description);
        content.add(Box.createVerticalStrut(32));

        content.add(createFeatureLabel(
                "Fresh and quality products"));

        content.add(Box.createVerticalStrut(14));

        content.add(createFeatureLabel(
                "Simple and convenient ordering"));

        content.add(Box.createVerticalStrut(14));

        content.add(createFeatureLabel(
                "Flexible delivery time slots"));

        content.add(Box.createVerticalStrut(14));

        content.add(createFeatureLabel(
                "Easy order and invoice management"));

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.gridy = 0;

        constraints.weightx = 1;
        constraints.weighty = 1;

        constraints.anchor = GridBagConstraints.WEST;

        constraints.insets =
                new Insets(25, 40, 25, 20);

        panel.add(content, constraints);

        return panel;
    }

    private JLabel createFeatureLabel(String text) {

        JLabel label = new JLabel("\u2713  " + text);

        label.setFont(
                new Font("SansSerif", Font.BOLD, 15));

        label.setForeground(GUITheme.PRIMARY_DARK);

        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JPanel createNavigationPanel() {

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(GUITheme.BACKGROUND);

        panel.setBorder(
                new EmptyBorder(18, 18, 18, 18));

        JPanel card = UIComponents.createCardPanel();

        card.setLayout(new GridBagLayout());

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                GUITheme.BORDER),
                        new EmptyBorder(25, 25, 25, 25)
                )
        );

        JPanel content = new JPanel(new GridBagLayout());

        content.setOpaque(false);

        JLabel title = UIComponents.createTitle(
                "Welcome to FreshMart");

        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel description = UIComponents.createMutedLabel(
                "<html><center>Your everyday grocery "
                        + "shopping starts here.</center></html>");

        description.setHorizontalAlignment(
                SwingConstants.CENTER);

        JButton loginButton =
                UIComponents.createPrimaryButton("Login");

        JButton registerButton =
                UIComponents.createSecondaryButton(
                        "Create an Account");

        loginButton.setPreferredSize(
                new Dimension(320, 48));

        registerButton.setPreferredSize(
                new Dimension(320, 48));

        loginButton.addActionListener(
                e -> mainFrame.showLogin());

        registerButton.addActionListener(
                e -> mainFrame.showRegistration());

        GridBagConstraints constraints =
                new GridBagConstraints();

        constraints.gridx = 0;
        constraints.weightx = 1;

        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 12, 0);

        content.add(title, constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 35, 0);

        content.add(description, constraints);

        constraints.gridy = 2;
        constraints.insets = new Insets(0, 0, 15, 0);

        content.add(loginButton, constraints);

        constraints.gridy = 3;
        constraints.insets = new Insets(0, 0, 0, 0);

        content.add(registerButton, constraints);

        GridBagConstraints cardConstraints =
                new GridBagConstraints();

        cardConstraints.weightx = 1;

        cardConstraints.fill =
                GridBagConstraints.HORIZONTAL;

        card.add(content, cardConstraints);

        GridBagConstraints panelConstraints =
                new GridBagConstraints();

        panelConstraints.weightx = 1;
        panelConstraints.weighty = 1;

        panelConstraints.fill =
                GridBagConstraints.BOTH;

        panel.add(card, panelConstraints);

        return panel;
    }

    private JPanel createFooter() {

        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.CENTER));

        footer.setBackground(GUITheme.WHITE);

        footer.setBorder(
                new EmptyBorder(10, 10, 10, 10));

        footer.add(UIComponents.createMutedLabel(
                "FreshMart Grocery Delivery System"));

        return footer;
    }

    // Display the background image with a smooth fade effect.
    private static class BackgroundPanel extends JPanel {

        private BufferedImage backgroundImage;

        public BackgroundPanel() {

            setBackground(new Color(235, 249, 235));

            loadBackgroundImage();
        }

        private void loadBackgroundImage() {

            URL imageUrl = WelcomePanel.class.getResource(
                    "/images/freshmart-background.png");

            if (imageUrl == null) {

                System.err.println(
                        "Welcome background image was not found.");

                return;
            }

            try {

                backgroundImage = ImageIO.read(imageUrl);

            } catch (IOException exception) {

                System.err.println(
                        "Unable to load welcome background image.");
            }
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            if (backgroundImage == null
                    || getWidth() <= 0
                    || getHeight() <= 0) {

                return;
            }

            Graphics2D g2 =
                    (Graphics2D) graphics.create();

            try {

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC
                );

                g2.setRenderingHint(
                        RenderingHints.KEY_RENDERING,
                        RenderingHints.VALUE_RENDER_QUALITY
                );

                int width = getWidth();
                int height = getHeight();

                // Scale the image without changing its aspect ratio.
                double scale = Math.max(
                        (double) width
                                / backgroundImage.getWidth(),

                        (double) height
                                / backgroundImage.getHeight()
                );

                int imageWidth = (int) Math.ceil(
                        backgroundImage.getWidth() * scale);

                int imageHeight = (int) Math.ceil(
                        backgroundImage.getHeight() * scale);

                int imageX = width - imageWidth;
                int imageY = height - imageHeight;

                g2.drawImage(
                        backgroundImage,
                        imageX,
                        imageY,
                        imageWidth,
                        imageHeight,
                        null
                );

                // Blend the image with a light green gradient.
                LinearGradientPaint gradient =
                        new LinearGradientPaint(
                                0,
                                0,
                                width,
                                0,

                                new float[]{
                                        0.0f,
                                        0.40f,
                                        0.70f,
                                        1.0f
                                },

                                new Color[]{
                                        new Color(240, 252, 240, 250),
                                        new Color(240, 252, 240, 225),
                                        new Color(240, 252, 240, 90),
                                        new Color(240, 252, 240, 0)
                                }
                        );

                g2.setPaint(gradient);

                g2.fillRect(0, 0, width, height);

            } finally {

                g2.dispose();
            }
        }
    }
}