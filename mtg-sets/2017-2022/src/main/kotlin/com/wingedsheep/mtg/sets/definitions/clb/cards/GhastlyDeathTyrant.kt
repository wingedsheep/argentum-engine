package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhastlyDeathTyrant = card("Ghastly Death Tyrant") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Beholder Skeleton"
    power = 6
    toughness = 5
    oracleText = "When this creature enters, choose one —\n" +
        "• Disintegration Ray — Destroy target enchantment an opponent controls. You lose life equal to " +
        "its mana value.\n" +
        "• Death Ray — Creatures you control gain deathtouch until end of turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = ModalEffect.chooseOne(
            mode("Disintegration Ray") {
                val t = target(TargetFilter(GameObjectFilter.Enchantment.opponentControls()))
                effect = Effects.Destroy(t) then Effects.LoseLife(DynamicAmounts.manaValueOf(t), EffectTarget.Controller)
            },
            mode("Death Ray") {
                effect = Patterns.Group.grantKeywordToAll(Keyword.DEATHTOUCH, GroupFilter.AllCreaturesYouControl)
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "127"
        artist = "Peter Polach"
        imageUri = "https://cards.scryfall.io/normal/front/5/6/564728ed-dbf0-471c-a34a-5bd3b486b7e5.jpg?1783922764"
    }
}
