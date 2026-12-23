package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlChangeDirection
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Seraph = card("Seraph") {
    manaCost = "{6}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 4
    toughness = 4
    oracleText = "Flying\n" +
        "Whenever a creature dealt damage by this creature this turn dies, put that card onto the " +
        "battlefield under your control at the beginning of the next end step. Sacrifice the creature when " +
        "you lose control of this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.damagedCreatureDies()
        effect = Effects.Pipeline {
            val victim = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            run(
                Effects.CreateDelayedTrigger(
                    step = Step.END,
                    carry = listOf(victim),
                    effect = Effects.Pipeline {
                        val returned = moveTracked(victim, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                        run(
                            Effects.CreateDelayedTrigger(
                                trigger = Triggers.or(
                                    Triggers.self.leaves(),
                                    Triggers.self.controlChanges(ControlChangeDirection.LOST)
                                ),
                                watchedTarget = EffectTarget.Self,
                                fireOnce = true,
                                expiry = DelayedTriggerExpiry.Never,
                                carry = listOf(returned),
                                effect = Effects.SacrificeTarget(returned.asTarget)
                            )
                        )
                    }
                )
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "51"
        artist = "Christopher Rush"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab675291-3189-43f3-b11b-0724eca8b941.jpg?1783947520"
        ruling("2007-09-16", "If Seraph isn’t on the battlefield at the time the other creature is put into a graveyard, the ability won’t trigger. However, the ability does trigger if Seraph and the other creature are put into the graveyard at the same time.")
        ruling("2007-09-16", "If the other creature is a token, it will cease to exist after being exiled. It won’t be returned to the battlefield.")
        ruling("2007-09-16", "If the other creature ceases to be a creature card after it leaves the battlefield (it’s an animated Mishra’s Factory, for example), it will be returned to the battlefield by this ability and you will have to sacrifice it when you lose control of Seraph.")
        ruling("2007-09-16", "Once the ability triggers, you’ll return the card to the battlefield under your control at the end of the turn even if you no longer control Seraph at that time. In fact, if Seraph leaves the battlefield before the card is returned to the battlefield, you’ll never have to sacrifice it as a result of this ability. If Seraph remains on the battlefield but changes controllers before the card is returned, you’ll still get the returned card. However, in that scenario, you’ll still have to sacrifice it if you later regain control Seraph and then lose control of it once more.")
        ruling("2004-10-04", "You do not get the creature back if the creature is not still in the graveyard at the end of the turn.")
    }
}
