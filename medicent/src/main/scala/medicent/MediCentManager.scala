package medicent

import scala.collection.mutable.ListBuffer
import java.io.*
import java.time.YearMonth

class MediCentManager[T <: HealthItem] extends Serializable:

  private val items = ListBuffer[T]()
  private var monthlyBudgets = Map[YearMonth, Double]()

  def addItem(item: T): Unit =
    items += item

  def allItems: List[T] =
    items.toList

  def setBudget(month: YearMonth, amount: Double): Unit =
    monthlyBudgets += (month -> amount)

  def totalForMonth(month: YearMonth): Double =
    items.filter(_.month == month).map(_.cost).sum

  def budgetForMonth(month: YearMonth): Double =
    monthlyBudgets.getOrElse(month, 0.0)

  def remainingBudget(month: YearMonth): Double =
    budgetForMonth(month) - totalForMonth(month)

  def monthlyHistory: Map[YearMonth, Double] =
    items
      .groupBy(_.month)
      .view
      .mapValues(_.map(_.cost).sum)
      .toMap

  def save(path: String): Unit =
    val oos = ObjectOutputStream(FileOutputStream(path))
    try oos.writeObject(this) finally oos.close()

  def load(path: String): MediCentManager[T] =
    val file = File(path)
    if file.exists() then
      val ois = ObjectInputStream(FileInputStream(file))
      try ois.readObject().asInstanceOf[MediCentManager[T]]
      finally ois.close()
    else this
