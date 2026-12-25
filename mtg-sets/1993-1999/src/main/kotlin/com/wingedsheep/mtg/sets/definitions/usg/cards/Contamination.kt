package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Contamination = card("Contamination") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, sacrifice this enchantment unless you sacrifice a creature.\n" +
        "If a land is tapped for mana, it produces {B} instead of any other type and amount."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(Costs.pay.Sacrifice(GameObjectFilter.Creature), Effects.SacrificeTarget(EffectTarget.Self))
    }

    staticAbility {
        ability = ReplaceLandManaColor(
            GameObjectFilter.Land, produces = ManaSymbol.Colored(Color.BLACK), singleMana = true
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "123"
        artist = "Stephen Daniele"
        imageUri = "https://cards.scryfall.io/normal/front/8/6/86067dfe-65c3-4c96-bccd-b3915d6663f9.jpg?1783946347"
        ruling("2004-10-04", "The second ability of this card is a replacement effect, not a triggered ability.")
        ruling("2004-10-04", "External effects that generate more mana still generate their additional mana as directed without being affected by this card. Effects which generate more mana based on what type of mana the land produces will be affected in color but not in amount.")
        ruling("2004-10-04", "You choose whether to sacrifice a creature or not on resolution. If not, then you sacrifice Contamination. You can choose to not sacrifice even if you no longer control Contamination on resolution.")
    }
}
