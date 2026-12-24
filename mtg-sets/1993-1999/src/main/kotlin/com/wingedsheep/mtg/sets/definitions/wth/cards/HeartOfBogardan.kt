package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeartOfBogardan = card("Heart of Bogardan") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep {2} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "When a player doesn't pay this enchantment's cumulative upkeep, this enchantment deals X damage " +
        "to target player or planeswalker and each creature that player or that planeswalker's controller " +
        "controls, where X is twice the number of age counters on this enchantment minus 2."

    cumulativeUpkeep(ManaCost.parse("{2}")) { age ->
        val recipient = target(Targets.PlayerOrPlaneswalker)
        val damage = age * 2 - 2
        val creatures = GameObjectFilter.Creature.targetPlayerControls(recipient) or
            GameObjectFilter.Creature.targetPlayerControls(EffectTarget.TargetController)
        effect = Effects.DealDamage(damage, recipient) then
            // A targeted planeswalker that is also a creature is dealt the damage once.
            Patterns.Group.dealDamageToAll(damage, GroupFilter(creatures, excludeTarget = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/4/e/4e30d025-1df9-4a08-b686-037e9cbf23a6.jpg?1783946726"
        ruling("2008-04-01", "In other words, if you sacrifice Heart of Bogardan rather than pay its cumulative upkeep, X is equal to the amount of mana last spent to pay its cumulative upkeep.")
    }
}
