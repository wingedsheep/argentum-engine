package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Rise of the Hobgoblins — Eventide #145
 * {R/W}{R/W} · Enchantment
 *
 * When this enchantment enters, you may pay {X}. If you do, create X 1/1 red and white Goblin
 * Soldier creature tokens.
 * {R/W}: Red creatures and white creatures you control gain first strike until end of turn.
 *
 * X is chosen and paid as the trigger resolves ([Effects.MayPayX]). "Red creatures and white
 * creatures" is one group of creatures that are red or white, so a red-and-white creature is
 * granted first strike once; the group is locked in at resolution.
 */
val RiseOfTheHobgoblins = card("Rise of the Hobgoblins") {
    manaCost = "{R/W}{R/W}"
    colorIdentity = "RW"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, you may pay {X}. If you do, create X 1/1 red and white " +
        "Goblin Soldier creature tokens.\n" +
        "{R/W}: Red creatures and white creatures you control gain first strike until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.MayPayX(
            then = Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.RED, Color.WHITE),
                creatureTypes = setOf("Goblin", "Soldier"),
                count = DynamicAmounts.xValue(),
                imageUri = "https://cards.scryfall.io/normal/front/e/8/e836db04-161c-4f4f-88d2-4271cec62008.jpg?1783942653",
            ),
            descriptionOverride = "You may pay {X}. If you do, create X 1/1 red and white Goblin Soldier " +
                "creature tokens.",
        )
    }

    activatedAbility {
        cost = Costs.Mana("{R/W}")
        effect = Patterns.Group.grantKeywordToAll(
            Keyword.FIRST_STRIKE,
            GroupFilter(GameObjectFilter.Creature.withAnyColor(Color.RED, Color.WHITE).youControl()),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "145"
        artist = "Jeff Miracola"
        flavorText = "A river even the merrow dare not cross."
        imageUri = "https://cards.scryfall.io/normal/front/5/3/53c5d47d-0c5c-4932-aaf1-df21b8b8daeb.jpg?1783942661"
    }
}
