package medicent

import java.time.YearMonth

case class GeneralHealthExpense(
                                 name: String,
                                 cost: Double,
                                 month: YearMonth
                               ) extends HealthItem
