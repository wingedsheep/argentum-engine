package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Awakener Druid
 * {2}{G}
 * Creature — Human Druid
 * 1/1
 *
 * When this creature enters, target Forest becomes a 4/5 green Treefolk creature for as long as
 * this creature remains on the battlefield. It's still a land.
 *
 * "Target Forest" is any land with the Forest subtype, under any player's control, and the
 * trigger is mandatory. The animate adds the creature type and Treefolk subtype (Layer 4), makes it
 * green (Layer 5) and sets base P/T 4/5 (Layer 7b) while keeping the land type. The source-keyed
 * [Duration.WhileSourceOnBattlefield] ends the effect the moment the Druid leaves, and means it
 * never applies if the Druid is already gone when the trigger resolves.
 */
val AwakenerDruid = card("Awakener Druid") {
    manaCost = "{2}{G}"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 1
    oracleText = "When this creature enters, target Forest becomes a 4/5 green Treefolk creature for " +
        "as long as this creature remains on the battlefield. It's still a land."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val forest = target(TargetFilter(GameObjectFilter.Land.withSubtype(Subtype.FOREST)))
        effect = Effects.BecomeCreature(
            target = forest,
            power = 4,
            toughness = 5,
            creatureTypes = setOf("Treefolk"),
            colors = setOf("GREEN"),
            duration = Duration.WhileSourceOnBattlefield("Awakener Druid")
        )
        description = "When this creature enters, target Forest becomes a 4/5 green Treefolk creature " +
            "for as long as this creature remains on the battlefield. It's still a land."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "167"
        artist = "Jason Chan"
        flavorText = "The druids of Mazar treat each seedcone with respect for the warrior it will become."
        imageUri = "https://cards.scryfall.io/normal/front/8/2/821bd93c-e25e-4a8d-b4ec-b459ef37f6c8.jpg?1783942366"
        ruling("2009-10-01", "Awakener Druid's ability affects a land with the land type Forest, not necessarily a land with the name Forest.")
        ruling("2009-10-01", "Awakener Druid's ability is mandatory. When it enters, you must target a Forest (if there is one), even if you don't control that Forest.")
        ruling("2009-10-01", "If Awakener Druid leaves the battlefield before its \"enters\" ability resolves, nothing happens to the targeted Forest when that ability resolves. It won't become a creature.")
        ruling("2009-10-01", "If the targeted Forest entered this turn, it will be affected by \"summoning sickness\" once it becomes a Treefolk. You won't be able to attack with it or use its activated abilities that have {T} in the cost (including its mana ability).")
        ruling("2009-10-01", "If Awakener Druid and the Treefolk are dealt lethal damage at the same time, both will be destroyed. However, if Awakener Druid leaves the battlefield before the Treefolk is dealt damage, it will immediately revert to being just a land and thus can't be dealt damage.")
    }
}
