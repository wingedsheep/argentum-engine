package com.wingedsheep.mtg.sets.definitions.c15.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GreatOakGuardian = card("Great Oak Guardian") {
    manaCost = "{5}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 4
    toughness = 5
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "Reach\n" +
        "When this creature enters, creatures target player controls get +2/+2 until end of turn. Untap them."

    keywords(Keyword.FLASH, Keyword.REACH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(Targets.Player)
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t)),
            Effects.ModifyStats(2, 2, EffectTarget.IterationEntity) then Effects.Untap(EffectTarget.IterationEntity),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "37"
        artist = "Steven Belledin"
        flavorText = "His roots reach deep and grip hard."
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be0637cd-ccc4-4314-801d-9f780e5476c2.jpg?1783938108"
        ruling("2015-11-04", "Any creatures controlled by the player that are already untapped will just get +2/+2 until end of turn.")
        ruling("2015-11-04", "Great Oak Guardian's last ability targets only the player, not any creatures. Creatures with shroud that player controls will be affected, for example.")
    }
}
