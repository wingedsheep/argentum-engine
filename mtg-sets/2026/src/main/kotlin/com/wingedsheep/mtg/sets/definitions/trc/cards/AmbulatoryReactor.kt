package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AmbulatoryReactor = card("Ambulatory Reactor") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Artifact Creature — Borg"
    power = 2
    toughness = 5
    oracleText = "Artifact creatures you control have \"{T}: Add {C}. Spend this mana only to cast an artifact spell " +
        "or activate an ability of an artifact source.\""

    staticAbility {
        ability = GrantActivatedAbility(
            ability = ActivatedAbility(
                id = AbilityId.next(), cost = Costs.Tap,
                effect = Effects.AddColorlessMana(1, ManaRestriction.CardTypeSpellsOrAbilitiesOnly(CardType.ARTIFACT)),
                isManaAbility = true, timing = TimingRule.ManaAbility
            ),
            filter = GroupFilter(GameObjectFilter.ArtifactCreature.youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "David Auden Nash"
        flavorText = "The Tholian's extreme life support requirements were no longer relevant post-assimilation."
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a81140d-9279-4ca5-be68-ec990cf541a6.jpg?1793020895"
        ruling("2026-10-07", "An \"artifact source\" is any object with the card type artifact. This means you could spend the mana to activate an ability of an artifact you control or an artifact card in your hand or graveyard, for example.")
    }
}
