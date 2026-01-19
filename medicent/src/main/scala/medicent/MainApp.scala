package medicent

import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.*
import scalafx.scene.layout.VBox
import java.time.YearMonth

object MainApp extends JFXApp3:

  override def start(): Unit =
    val manager = new MediCentManager[HealthItem]()

    val txtName = new TextField:
      promptText = "Expense name"

    val txtCost = new TextField:
      promptText = "Cost"

    val txtMonth = new TextField:
      promptText = "Month (YYYY-MM, e.g. 2026-01)"

    val cmbType = new ComboBox[String](
      List("Medication", "Mental Health", "General Health")
    )

    val lblSummary = new Label("Summary")

    val btnAdd = new Button("Add Expense")
    btnAdd.onAction = _ =>
      try
        val month = YearMonth.parse(txtMonth.text.value)
        val cost = txtCost.text.value.toDouble
        val name = txtName.text.value

        val expense: HealthItem = cmbType.value.value match
          case "Medication" =>
            Medication(name, cost, 30, month)
          case "Mental Health" =>
            MentalHealthExpense(name, cost, month)
          case _ =>
            GeneralHealthExpense(name, cost, month)

        manager.addItem(expense)
        lblSummary.text =
          s"Spent this month: RM${manager.totalForMonth(month)}"

      catch
        case _: Exception =>
          lblSummary.text =
            "Invalid input. Use YYYY-MM for month and numbers for cost."

    stage = new JFXApp3.PrimaryStage:
      title = "MediCent"
      scene = new Scene:
        root = new VBox(10,
          txtName,
          txtCost,
          txtMonth,
          cmbType,
          btnAdd,
          lblSummary
        )
