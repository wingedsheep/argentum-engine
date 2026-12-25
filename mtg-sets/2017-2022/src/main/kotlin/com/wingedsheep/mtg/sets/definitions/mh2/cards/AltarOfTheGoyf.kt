package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AltarOfTheGoyf = card("Altar of the Goyf") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Kindred Artifact — Lhurgoyf"
    oracleText = "Whenever a creature you control attacks alone, it gets +X/+X until end of turn, where X is the " +
        "number of card types among cards in all graveyards.\n" +
        "Lhurgoyf creatures you control have trample."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
        effect = Effects.ModifyStats(DynamicAmounts.zone(Player.Each, Zone.GRAVEYARD).distinctTypes(), DynamicAmounts.zone(Player.Each, Zone.GRAVEYARD).distinctTypes(), EffectTarget.TriggeringEntity)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Lhurgoyf")))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "220"
        artist = "Yeong-Hao Han"
        flavorText = "\"What dies grows the [illegible]\"\n—Clawed-out statue inscription"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e0b3a98f-2b3c-438b-b78c-eef8d917f68e.jpg?1783926806"
        ruling("2021-06-18", "If Altar of the Goyf somehow becomes a creature and the effect allows to keep its other types, it will give itself trample.")
        ruling("2021-06-18", "A creature attacks alone if it's the only creature declared as an attacker during the declare attackers step (including creatures controlled by your teammates, if applicable). For example, Altar of the Goyf's first ability won't trigger if you attack with multiple creatures and all but one of them are removed from combat.")
        ruling("2021-06-18", "The card types that can appear in a graveyard are artifact, battle, creature, enchantment, instant, kindred, land, planeswalker, and sorcery. Legendary, basic, and snow are supertypes, not card types; Aura and Lhurgoyf are subtypes, not card types.")
        ruling("2024-06-07", "Kindred is a card type that allows noncreature cards to have creature types. For example, Echoes of Eternity is an Eldrazi (although not a creature) while on the battlefield and an Eldrazi card (although not a creature card) in zones other than the battlefield.")
        ruling("2024-06-07", "While it appears only on cards that already have other card types, kindred is a card type and will be counted by effects that refer to the number of card types among cards in a zone.")
        ruling("2024-06-07", "This cards was originally printed with the \"tribal\" card type. That card type has been replaced with \"kindred\". This change does not affect the gameplay function of this card.")
    }
}
