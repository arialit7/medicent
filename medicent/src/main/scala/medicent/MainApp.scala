package medicent

import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.*
import scalafx.scene.layout.VBox
import scalafx.collections.ObservableBuffer
import scalafx.beans.property.*
import scalafx.geometry.Insets
import java.time.YearMonth

object MainApp extends JFXApp3:

  override def start(): Unit =
    val manager = new MediCentManager[HealthItem]()
    val tableData = ObservableBuffer.from(manager.allItems)

    // UI Styles
    val titleStyle = "-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f4c5c;"
    val sectionHeaderStyle = "-fx-font-weight: bold; -fx-text-fill: #0f4c5c;"

    val lblTitle = new Label("MediCent – Health Expense Tracker") { style = titleStyle }
    val lblSubtitle = new Label("Monitor medical & mental health spending") { style = "-fx-text-fill: #3a7f8f;" }

    val txtName = new TextField { promptText = "Expense name" }
    val txtCost = new TextField { promptText = "Cost (RM)" }
    val txtMonth = new TextField { promptText = "Month (YYYY-MM)" }

    val cmbType = new ComboBox[String](List("Medication", "Mental Health", "General Health")):
      promptText = "Expense type"

    val table = new TableView[HealthItem](tableData):
      columns ++= List(
        new TableColumn[HealthItem, String]("Name"):
          cellValueFactory = c => StringProperty(c.value.name)
          prefWidth = 150
        ,
        new TableColumn[HealthItem, Double]("Cost (RM)"):
          cellValueFactory = c => ObjectProperty(c.value.cost)
          prefWidth = 80
        ,
        new TableColumn[HealthItem, String]("Month"):
          cellValueFactory = c => StringProperty(c.value.month.toString)
          prefWidth = 100
        ,
        new TableColumn[HealthItem, String]("Category"):
          cellValueFactory = c =>
            StringProperty(c.value.getClass.getSimpleName.replace("Expense", ""))
          prefWidth = 120
      )
    table.prefHeight = 200

    val lblSummary = new Label("Total: RM0.00") { style = sectionHeaderStyle }
    val lblHistory = new Label("Monthly History") { style = sectionHeaderStyle }
    val lblHistoryData = new Label("No data yet") { style = "-fx-text-fill: #3a7f8f;" }

    val btnAdd = new Button("Add Expense"):
      style = "-fx-background-color: #4db6ac; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16 8 16;"
      onAction = _ =>
        try
          val month = YearMonth.parse(txtMonth.text.value)
          val cost = txtCost.text.value.toDouble
          val name = txtName.text.value
          val eType = Option(cmbType.value.value).getOrElse("General Health")

          val expense: HealthItem = eType match
            case "Medication"    => Medication(name, cost, 30, month)
            case "Mental Health" => MentalHealthExpense(name, cost, month)
            case _               => GeneralHealthExpense(name, cost, month)

          manager.addItem(expense)
          tableData += expense

          lblSummary.text = s"Total for $month: RM${manager.totalForMonth(month)}"

          lblHistoryData.text = manager.monthlyHistory
            .toList
            .sortBy(_._1)
            .map { case (m, total) => s"$m -> RM$total" }
            .mkString("\n")

          // FIX: Wrapping the Alert in parentheses so showAndWait() works correctly
          val successAlert = new Alert(Alert.AlertType.Information):
            title = "Expense Added"
            headerText = "Saved successfully"
            contentText = s"$name (RM$cost) added."
          successAlert.showAndWait()

        catch
          case _: Exception =>
            // FIX: Explicitly creating the alert object for the catch block
            val errorAlert = new Alert(Alert.AlertType.Error):
              title = "Invalid Input"
              headerText = "Please check your data"
              contentText = "• Month must be YYYY-MM\n• Cost must be numeric\n• Select an expense type"
            errorAlert.showAndWait()

    stage = new JFXApp3.PrimaryStage:
      title = "MediCent"
      scene = new Scene:
        root = new VBox(12):
          padding = Insets(20)
          style = "-fx-background-color: #e0f2f1;"
          children = Seq(
            lblTitle, lblSubtitle, new Separator(),
            txtName, txtCost, txtMonth, cmbType, btnAdd,
            new Separator(),
            new Label("Expense History:"),
            table,
            lblSummary,
            lblHistory,
            lblHistoryData
          )