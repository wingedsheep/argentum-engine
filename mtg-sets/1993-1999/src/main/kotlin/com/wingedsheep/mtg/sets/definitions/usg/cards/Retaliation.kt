package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Retaliation = card("Retaliation") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Creatures you control have \"Whenever this creature becomes blocked by a creature, this creature " +
        "gets +1/+1 until end of turn.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature),
                effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
            ),
            filter = GroupFilter.AllCreaturesYouControl
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "272"
        artist = "Tom Fleming"
        flavorText = "A foul, metallic stench clogged Urza's senses. It was then he knew his brother was no more."
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a6e3814-5b9f-40da-8205-263fc49294da.jpg?1783946311"
    }
}
