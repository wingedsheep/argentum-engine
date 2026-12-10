package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Firespout
 * {2}{R/G}
 * Sorcery
 *
 * Firespout deals 3 damage to each creature without flying if {R} was spent to cast this spell and
 * 3 damage to each creature with flying if {G} was spent to cast this spell. (Do both if {R}{G} was
 * spent.)
 *
 * Checked on resolution with `ManaSpentToCastIncludes`. With {R}{G} spent, every creature is dealt
 * 3 damage in one simultaneous event; otherwise only the half whose colour was spent applies.
 */
val Firespout = card("Firespout") {
    manaCost = "{2}{R/G}"
    typeLine = "Sorcery"
    oracleText = "Firespout deals 3 damage to each creature without flying if {R} was spent to cast this spell " +
        "and 3 damage to each creature with flying if {G} was spent to cast this spell. " +
        "(Do both if {R}{G} was spent.)"

    spell {
        // {R}{G} spent: one simultaneous damage event to every creature, not two sequential halves.
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredRed = 1, requiredGreen = 1),
            then = Patterns.Group.dealDamageToAll(3, GroupFilter(GameObjectFilter.Creature)),
            otherwise = Effects.If(
                condition = Conditions.ManaSpentToCastIncludes(requiredRed = 1),
                then = Patterns.Group.dealDamageToAll(
                    3,
                    GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING)),
                ),
                otherwise = Effects.If(
                    condition = Conditions.ManaSpentToCastIncludes(requiredGreen = 1),
                    then = Patterns.Group.dealDamageToAll(
                        3,
                        GroupFilter(GameObjectFilter.Creature.withKeyword(Keyword.FLYING)),
                    ),
                ),
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "205"
        artist = "Jeff Miracola"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/13454f69-1458-4c03-ab02-bd697a32eb17.jpg?1783942722"
        ruling("2016-06-08", "This spell cares about what mana was spent to pay its total cost, not just what mana was spent to pay the hybrid mana symbol in its cost.")
        ruling("2016-06-08", "This spell checks on resolution to see if any mana of the appropriate colors were spent to pay its cost. It doesn't matter how much mana of that color was spent; the effect isn't multiplied.")
        ruling("2016-06-08", "If this spell is copied, the copy will not have had any colors of mana paid for it, no matter what colors were spent on the original spell.")
    }
}
