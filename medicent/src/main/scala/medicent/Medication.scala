package medicent

import java.time.YearMonth

case class Medication(
                       name: String,
                       cost: Double,
                       daysSupply: Int,
                       month: YearMonth
                     ) extends HealthItem
