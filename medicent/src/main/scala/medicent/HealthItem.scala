package medicent

import java.io.Serializable
import java.time.YearMonth

trait HealthItem extends Serializable:
  def name: String
  def cost: Double
  def month: YearMonth

