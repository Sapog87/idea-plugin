package org.jetbrains.plugins.template.factory

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBTextField
import com.intellij.ui.content.ContentFactory
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.event.ActionEvent
import java.awt.event.KeyAdapter
import java.awt.event.KeyEvent
import javax.swing.*
import javax.swing.border.EmptyBorder

class AgentToolWindowFactory : ToolWindowFactory {
    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val toolWindowContent = AgentToolWindowContent()
        val content = ContentFactory.getInstance().createContent(toolWindowContent.content, "", false)
        toolWindow.contentManager.addContent(content)
    }

    private class AgentToolWindowContent {
        val content: JPanel = JPanel(BorderLayout())

        private val historyPanel = JPanel()
        private val scrollPane: JScrollPane
        private val inputField = JBTextArea(5, 40).apply {
            lineWrap = true
            wrapStyleWord = true
        }
        private val glue = Box.createVerticalGlue()

        init {
            historyPanel.layout = BoxLayout(historyPanel, BoxLayout.Y_AXIS)
            historyPanel.border = EmptyBorder(5, 5, 5, 5)

            historyPanel.add(glue)

            scrollPane = JBScrollPane(historyPanel)
            scrollPane.verticalScrollBar.unitIncrement = 16

            inputField.minimumSize = Dimension(200, 30)

            inputField.inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "sendMessage")
            inputField.inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, KeyEvent.CTRL_DOWN_MASK), "insertNewLine")

            inputField.actionMap.put("sendMessage", object : AbstractAction() {
                override fun actionPerformed(e: ActionEvent?) {
                    val text = inputField.text.trim()
                    if (text.isNotEmpty()) {
                        addMessage(text)
                        inputField.text = ""
                    }
                }
            })

            inputField.actionMap.put("insertNewLine", object : AbstractAction() {
                override fun actionPerformed(e: ActionEvent?) {
                    inputField.append("\n")
                }
            })

            val inputPanel = JPanel(BorderLayout())
            inputPanel.add(JScrollPane(inputField), BorderLayout.CENTER)

            content.add(scrollPane, BorderLayout.CENTER)
            content.add(inputPanel, BorderLayout.SOUTH)
        }

        private fun addMessage(message: String) {
            val label = JLabel("""
                    <html>
                        ${message.replace("\n", "<br>")}
                    </html>
                """.trimIndent())
            label.horizontalAlignment = SwingConstants.RIGHT
            label.border = BorderFactory.createEmptyBorder(5, 5, 5, 5)
            label.isOpaque = true

            // Ограничим размер пузыря
            val bubbleWrapper = JPanel()
            bubbleWrapper.layout = BoxLayout(bubbleWrapper, BoxLayout.X_AXIS)
            bubbleWrapper.isOpaque = false
            bubbleWrapper.border = EmptyBorder(4, 0, 4, 0)

            historyPanel.add(Box.createVerticalStrut(10))
            historyPanel.add(label)
            historyPanel.revalidate()
            historyPanel.repaint()

            // Scroll to bottom
            SwingUtilities.invokeLater {
                val vertical = scrollPane.verticalScrollBar
                vertical.value = vertical.maximum
            }
        }
    }
}