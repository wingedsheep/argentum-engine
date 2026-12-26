package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.ReplaceLifeGainWith
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

val NefariousLich = card("Nefarious Lich") {
    manaCost = "{B}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "If damage would be dealt to you, exile that many cards from your graveyard instead. If you can't, " +
        "you lose the game.\n" +
        "If you would gain life, draw that many cards instead.\n" +
        "When this enchantment leaves the battlefield, you lose the game."

    replacementEffect(
        ReplaceDamageWith(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You),
            replacementEffect = Effects.Pipeline {
                val count = DynamicAmounts.wouldBeDamage()
                val chosen = chooseExactly(
                    count, gather(Zone.GRAVEYARD, Player.You),
                    prompt = "Exile cards from your graveyard instead of being dealt damage"
                )
                exile(chosen)
                ifThen(Conditions.CompareAmounts(chosen.count, ComparisonOperator.LT, count)) {
                    run(Effects.LoseGame())
                }
            }
        )
    )

    replacementEffect(
        ReplaceLifeGainWith(
            replacementEffect = Effects.DrawCards(DynamicAmounts.replacementLifeGainAmount()),
            appliesTo = EventPattern.LifeGainEvent(Player.You)
        )
    )

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.LoseGame()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "153"
        artist = "Jerry Tiritilli"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d90f5a4e-8c3a-4803-bb59-d3d7c23761db.jpg?1783945242"
        ruling("2004-10-04", "If you were going to gain life and you also have a replacement that can turn card drawing into life gain on the battlefield, you can gain life by using the Lich to turn the original life gain into card drawing, and then using the other replacement to turn a card draw into life gain. Nefarious Lich will not replace the life gain with a card draw again because it has already acted on this event.")
        ruling("2004-10-04", "This card will not prevent you from losing the game due to zero or less life.")
    }
}
