package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AethericAmplifier = card("Aetheric Amplifier") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{4}, {T}: Choose one. Activate only as a sorcery.\n" +
        "• Double the number of each kind of counter on target permanent.\n" +
        "• Double the number of each kind of counter you have."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddAnyColorMana()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = ModalEffect.chooseOne(
            mode("Double the number of each kind of counter on target permanent") {
                val permanent = target(TargetFilter.Permanent)
                effect = Effects.DoubleAllCounters(permanent)
            },
            mode("Double the number of each kind of counter you have") {
                effect = Effects.DoubleAllCounters(EffectTarget.Controller)
            }
        )
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "Victor Sales"
        imageUri = "https://cards.scryfall.io/normal/front/2/1/21c33a91-b02c-43ec-a385-aa0349928f9c.jpg?1783907748"
        ruling("2025-02-07", "To double the number of a kind of counters on a permanent, put a number of that kind of counters on it equal to the number it already has. Other cards that interact with putting counters on it will interact with this effect accordingly. The same is true for doubling the number of counters on a player.")
    }
}
