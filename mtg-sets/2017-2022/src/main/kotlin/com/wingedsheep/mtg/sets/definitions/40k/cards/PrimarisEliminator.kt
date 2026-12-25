package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PrimarisEliminator = card("Primaris Eliminator") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Astartes Warrior"
    power = 3
    toughness = 2
    oracleText = "When this creature enters, choose one —\n" +
        "• Executioner Round — Destroy target creature.\n" +
        "• Hyperfrag Round — Creatures target player controls get -2/-2 until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            mode("Executioner Round — Destroy target creature") {
                val t = target(TargetFilter.Creature)
                effect = Effects.Destroy(t)
            },
            mode("Hyperfrag Round — Creatures target player controls get -2/-2 until end of turn") {
                val t = target(Targets.Player)
                effect = Patterns.Group.modifyStatsForAll(-2, -2, GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t)))
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50★"
        artist = "Logan Feliciano"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d31c8091-a66d-4f01-975b-0242888a5942.jpg?1783920912"
    }
}
