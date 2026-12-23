package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LabyrinthMinotaur = card("Labyrinth Minotaur") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Minotaur"
    power = 1
    toughness = 4
    oracleText = "Whenever this creature blocks a creature, that creature doesn't untap during its controller's " +
        "next untap step."

    triggeredAbility {
        trigger = Triggers.self.blocks(attackerFilter = GameObjectFilter.Creature)
        effect = Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP,
            EffectTarget.TriggeringEntity,
            Duration.UntilAfterAffectedControllersNextUntap()
        )
        description = "Whenever this creature blocks a creature, that creature doesn't untap during its " +
            "controller's next untap step."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30a"
        artist = "Anson Maddocks"
        flavorText = "\"I doubt any Labyrinth Minotaurs still live—but then again, we Minotaurs are stubborn beings.\"\n—Onatah, Anaba Shaman"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb8c1786-a2c1-43f9-9cef-8c4542833093.jpg?1783947297"
        ruling("2009-10-01", "If the creature Labyrinth Minotaur blocked is untapped at the time its controller’s next untap step begins, this ability has no effect. It won’t apply at some later time when that creature is tapped.")
        ruling("2009-10-01", "Labyrinth Minotaur doesn’t track the creature’s controller. If the affected creature changes controllers before its old controller’s next untap step, this ability will prevent it from being untapped during its new controller’s next untap step.")
    }
}
