package com.skyrelics

import com.badlogic.gdx.ApplicationAdapter
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.Input
import com.badlogic.gdx.InputProcessor
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.glutils.ShapeRenderer
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType
import kotlin.math.*

/**
 * MyPlace-SkyRelics Arena - Minimal Working Version
 * Hub World with white shell environment and holographic displays
 */
class SimpleHub : ApplicationAdapter(), InputProcessor {
    
    private lateinit var batch: SpriteBatch
    private lateinit var shapeRenderer: ShapeRenderer
    private lateinit var font: BitmapFont
    
    private var time = 0f
    private var showMenu = false
    
    override fun create() {
        batch = SpriteBatch()
        shapeRenderer = ShapeRenderer()
        font = BitmapFont()
        
        Gdx.input.inputProcessor = this
        
        println("=== MyPlace-SkyRelics Arena Hub Initialized ===")
        println("Welcome to MyPlace-SkyRelics - Your Avatar Power Testing Facility")
        println("Press SPACE to toggle menu")
    }
    
    override fun render() {
        time += Gdx.graphics.deltaTime
        
        // White shell background with shimmer
        val shimmer = sin(time * 2f) * 0.05f + 0.95f
        Gdx.gl.glClearColor(shimmer, shimmer, shimmer, 1f)
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT)
        
        // Draw holographic TV
        drawHolographicTV()
        
        // Draw menu if active
        if (showMenu) {
            drawMenu()
        }
        
        // Draw UI
        drawUI()
    }
    
    private fun drawHolographicTV() {
        val centerX = Gdx.graphics.width / 2f
        val centerY = Gdx.graphics.height / 2f + 100f
        val width = 300f
        val height = 150f
        
        // TV frame
        shapeRenderer.begin(ShapeType.Line)
        val glowAlpha = 0.6f + sin(time * 4f) * 0.3f
        shapeRenderer.color = Color(0.3f, 0.7f, 1f, glowAlpha)
        shapeRenderer.rect(centerX - width/2, centerY - height/2, width, height)
        shapeRenderer.end()
        
        // TV content
        batch.begin()
        val alpha = 0.7f + sin(time * 1.5f) * 0.3f
        font.color = Color(0.5f, 0.8f, 1f, alpha)
        font.draw(batch, "MYPLACE-SKYRELICS", centerX - 80, centerY + 30)
        font.draw(batch, "Avatar Power Arena", centerX - 70, centerY)
        font.draw(batch, "Ready for Testing", centerX - 65, centerY - 30)
        batch.end()
    }
    
    private fun drawMenu() {
        val centerX = Gdx.graphics.width / 2f
        val centerY = Gdx.graphics.height / 2f - 100f
        
        // Menu background
        shapeRenderer.begin(ShapeType.Filled)
        shapeRenderer.color = Color(0f, 0f, 0f, 0.8f)
        shapeRenderer.rect(centerX - 150, centerY - 100, 300f, 200f)
        shapeRenderer.end()
        
        // Menu border
        shapeRenderer.begin(ShapeType.Line)
        shapeRenderer.color = Color.CYAN
        shapeRenderer.rect(centerX - 150, centerY - 100, 300f, 200f)
        shapeRenderer.end()
        
        // Menu items
        batch.begin()
        font.color = Color.YELLOW
        font.draw(batch, "MAIN MENU", centerX - 40, centerY + 80)
        font.color = Color.WHITE
        font.draw(batch, "1. Avatar Creator", centerX - 60, centerY + 40)
        font.draw(batch, "2. Power Testing", centerX - 60, centerY + 10)
        font.draw(batch, "3. Shooting Range", centerX - 60, centerY - 20)
        font.draw(batch, "4. Settings", centerX - 60, centerY - 50)
        font.draw(batch, "5. Exit", centerX - 60, centerY - 80)
        batch.end()
    }
    
    private fun drawUI() {
        batch.begin()
        font.color = Color(1f, 1f, 1f, 0.6f)
        font.draw(batch, "SPACE: Toggle Menu | ESC: Exit", 10f, 30f)
        font.draw(batch, "MyPlace-SkyRelics Arena v1.0", 10f, Gdx.graphics.height - 10f)
        batch.end()
    }
    
    override fun dispose() {
        batch.dispose()
        shapeRenderer.dispose()
        font.dispose()
    }
    
    override fun keyDown(keycode: Int): Boolean {
        when (keycode) {
            Input.Keys.SPACE -> showMenu = !showMenu
            Input.Keys.ESCAPE -> Gdx.app.exit()
            Input.Keys.NUM_1 -> println("Avatar Creator - Coming Soon!")
            Input.Keys.NUM_2 -> println("Power Testing - Coming Soon!")
            Input.Keys.NUM_3 -> println("Shooting Range - Coming Soon!")
            Input.Keys.NUM_4 -> println("Settings - Coming Soon!")
            Input.Keys.NUM_5 -> Gdx.app.exit()
        }
        return true
    }
    
    // Required InputProcessor methods
    override fun keyUp(keycode: Int) = false
    override fun keyTyped(character: Char) = false
    override fun touchDown(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchUp(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchCancelled(screenX: Int, screenY: Int, pointer: Int, button: Int) = false
    override fun touchDragged(screenX: Int, screenY: Int, pointer: Int) = false
    override fun mouseMoved(screenX: Int, screenY: Int) = false
    override fun scrolled(amountX: Float, amountY: Float) = false
}

fun main() {
    val config = Lwjgl3ApplicationConfiguration()
    config.setTitle("MyPlace-SkyRelics Arena")
    config.setWindowedMode(1200, 800)
    config.useVsync(true)
    
    // Launch 3D Hub by default
    try {
        Lwjgl3Application(Hub3D(), config)
    } catch (e: Exception) {
        println("3D Hub failed, falling back to 2D: ${e.message}")
        Lwjgl3Application(SimpleHub(), config)
    }
}