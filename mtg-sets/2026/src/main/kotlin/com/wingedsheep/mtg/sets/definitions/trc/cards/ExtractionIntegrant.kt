package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ExtractionIntegrant = card("Extraction Integrant") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Borg"
    power = 1
    toughness = 1
    oracleText = "Artifact creatures you control have menace and \"Whenever a creature blocks this creature, that " +
        "creature gets -1/-1 until end of turn.\""

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature),
                effect = Effects.ModifyStats(-1, -1, EffectTarget.TriggeringEntity)
            ),
            filter = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "59"
        artist = "Smirtouille"
        flavorText = "Talaxian resilience and musculature provided the framework for excellent, and terrifying, labor drones."
        imageUri = "https://cards.scryfall.io/normal/front/c/c/cc2d2abf-6f6b-48ee-842c-dfeda8b44b6d.jpg?1793020972"
        ruling("2026-10-07", "If an artifact creature you control is blocked by more than one creature, the triggered ability granted by Extraction Integrant will trigger once for each of those creatures.")
    }
}
