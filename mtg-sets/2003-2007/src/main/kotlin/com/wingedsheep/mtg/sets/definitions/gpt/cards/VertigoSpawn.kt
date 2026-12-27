package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VertigoSpawn = card("Vertigo Spawn") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 0
    toughness = 3
    oracleText = "Defender\n" +
        "Whenever this creature blocks a creature, tap that creature. That creature doesn't untap during its controller's next untap step."

    keywords(Keyword.DEFENDER)
    triggeredAbility {
        trigger = Triggers.self.blocks(attackerFilter = GameObjectFilter.Creature)
        effect = Effects.Tap(EffectTarget.TriggeringEntity) then Effects.GrantKeyword(
            AbilityFlag.DOESNT_UNTAP, EffectTarget.TriggeringEntity, Duration.UntilAfterAffectedControllersNextUntap()
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "42"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a1bdfb7d-029d-4a70-8ae3-ef9a27e729c3.jpg?1783943512"
        ruling("2006-02-01", "If the creature was already tapped when Vertigo Spawn blocked it, that creature still won't untap during its controller's next untap step.")
        ruling("2006-02-01", "If two Vertigo Spawns block the same creature, both abilities trigger, but each only affects the creature during its controller's next untap step. The creature can untap during its controller's untap step following that one.")
    }
}
