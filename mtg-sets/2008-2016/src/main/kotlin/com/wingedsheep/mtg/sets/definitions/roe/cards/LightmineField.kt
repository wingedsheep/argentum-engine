package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Lightmine Field
 * {2}{W}{W}
 * Enchantment
 *
 * Whenever one or more creatures attack, this enchantment deals damage to each of those
 * creatures equal to the number of attacking creatures.
 *
 * - One batch trigger per attacker declaration by any player, you included
 *   ([Triggers.anyPlayer]).
 * - "Those creatures" are the creatures declared as attackers this combat
 *   (`attackedThisCombat()`): a declared attacker removed from combat before resolution is
 *   still dealt damage, a creature put onto the battlefield attacking is not.
 * - The amount is the number of creatures attacking as the ability resolves (`attacking()`), so
 *   the removed creature isn't counted and the one put onto the battlefield attacking is.
 */
val LightmineField = card("Lightmine Field") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever one or more creatures attack, this enchantment deals damage to each of those " +
        "creatures equal to the number of attacking creatures."

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacks()
        effect = Patterns.Group.dealDamageToAll(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
            GroupFilter(GameObjectFilter.Creature.attackedThisCombat()),
        )
        description = "Whenever one or more creatures attack, this enchantment deals damage to each of those " +
            "creatures equal to the number of attacking creatures."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Eric Deschamps"
        flavorText = "If you want to kill a lot of goblins, just make sure your defenses look like fun."
        imageUri = "https://cards.scryfall.io/normal/front/5/6/5602b52a-5904-4780-9192-72990d07c975.jpg?1783942007"
        ruling(
            "2010-06-15",
            "Lightmine Field's ability triggers when any creatures attack, including your own."
        )
        ruling(
            "2010-06-15",
            "Which creatures are dealt damage is based on which creatures were declared as attackers during the " +
                "declare attackers step."
        )
        ruling(
            "2010-06-15",
            "How much damage each of those creatures is dealt is based how many creatures are attacking at the " +
                "time the ability resolves."
        )
    }
}
