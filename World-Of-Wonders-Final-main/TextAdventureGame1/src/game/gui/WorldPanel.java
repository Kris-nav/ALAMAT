package game.gui;

import game.core.*;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class WorldPanel extends JPanel implements Runnable {
    private Thread gameThread;
    private KeyHandler keyH = new KeyHandler();
    private Player player = new Player("resources/Avatar1.png");

    private int[][] mapData;
    private Image tilesetImage;
    private final int tileWidth = 16;
    private final int tileHeight = 16;
    private final int columns = 27;
    private final int TILE_DISPLAY_SIZE = 48;

    public WorldPanel() {
        this.setPreferredSize(new Dimension(1000, 700));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);

        // 1. Load the Tileset Image (The actual picture file)
        try {
            // Change this filename to match your actual tileset image file
            File imageFile = new File("resources/samplemap1_tileset.png");
            if (!imageFile.exists()) {
                System.err.println("CRITICAL: Tileset image file not found!");
            }
            this.tilesetImage = ImageIO.read(imageFile);
        } catch (IOException e) {
            System.err.println("Error loading tileset image!");
            e.printStackTrace();
        }

        // 2. Load the Map Data (The JSON/TMJ file)
        loadMap("resources/samplemap1.tmj");
    }

    public void start() {
        if (gameThread == null) {
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    private void loadMap(String path) {
        try {
            JSONParser parser = new JSONParser();
            JSONObject json = (JSONObject) parser.parse(new FileReader(path));
            JSONArray layers = (JSONArray) json.get("layers");
            JSONObject layer = (JSONObject) layers.get(0);
            JSONArray data = (JSONArray) layer.get("data");

            int width = ((Long) json.get("width")).intValue();
            int height = ((Long) json.get("height")).intValue();
            mapData = new int[height][width];

            for (int i = 0; i < data.size(); i++) {
                mapData[i / width][i % width] = ((Long) data.get(i)).intValue();
            }
            System.out.println("Map Loaded Successfully: " + width + "x" + height);
        } catch (Exception e) {
            System.err.println("Error loading map JSON: " + e.getMessage());
        }
    }

    @Override
    public void run() {
        while (gameThread != null) {
            player.update(keyH.up, keyH.down, keyH.left, keyH.right);
            repaint();
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (mapData != null) {
            for (int y = 0; y < mapData.length; y++) {
                for (int x = 0; x < mapData[y].length; x++) {
                    int tileId = mapData[y][x] - 1;

                    if (tileId >= 0) {
                        int sx = (tileId % columns) * tileWidth;
                        int sy = (tileId / columns) * tileHeight;

                        if (tilesetImage != null) {
                            g2.drawImage(tilesetImage,
                                    x * TILE_DISPLAY_SIZE, y * TILE_DISPLAY_SIZE,
                                    (x + 1) * TILE_DISPLAY_SIZE, (y + 1) * TILE_DISPLAY_SIZE,
                                    sx, sy, sx + tileWidth, sy + tileHeight, null);
                        } else {
                            // FALLBACK: Draw red squares if image failed
                            g2.setColor(Color.RED);
                            g2.drawRect(x * TILE_DISPLAY_SIZE, y * TILE_DISPLAY_SIZE, TILE_DISPLAY_SIZE, TILE_DISPLAY_SIZE);
                        }
                    }
                }
            }
        }

        if (player != null) {
            player.draw(g2);
        }
        g2.dispose();
    }
}