package medicent

import java.time.YearMonth

case class MentalHealthExpense(
                                name: String,
                                cost: Double,
                                month: YearMonth
                              ) extends HealthItem
