package com.wingedsheep.mtg.sets.definitions.woc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArchmageOfEchoes = card("Archmage of Echoes") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Wizard"
    power = 4
    toughness = 4
    oracleText = "Flying, ward {2}\n" +
        "Whenever you cast a Faerie or Wizard permanent spell, copy it. (The copy becomes a token.)"

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Permanent.withAnySubtype("Faerie", "Wizard"))
        effect = Effects.CopyTargetSpell(EffectTarget.TriggeringEntity, mayChooseNewTargets = false)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Olena Richards"
        flavorText = "\"The High Fae are capable of magics that would make even the great Gadwick himself seem little more than a clumsy apprentice.\"\n—Chulane, Teller of Tales"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c8a40d37-6bd7-4476-9968-36b1988f36e2.jpg?1783914988"
        ruling("2023-09-01", "The copy remembers any decisions that were made for the original spell as it was cast, including values chosen for X in its mana cost and whether any alternative or additional costs were chosen. For example, if the original creature spell had kicker and its kicker cost was paid, the copy will also be kicked.")
        ruling("2023-09-01", "A resolving copy of a permanent spell becomes a token, so the token isn't \"created.\" Effects that care about a token being created won't interact with a token that enters the battlefield from Archmage of Echoes's ability.")
    }
}
