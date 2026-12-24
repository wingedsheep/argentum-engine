package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.echo
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KarmicGuide = card("Karmic Guide") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel Spirit"
    power = 2
    toughness = 2
    oracleText = "Flying, protection from black\n" +
        "Echo {3}{W}{W} (At the beginning of your upkeep, if this came under your control since the " +
        "beginning of your last upkeep, sacrifice it unless you pay its echo cost.)\n" +
        "When this creature enters, return target creature card from your graveyard to the battlefield."

    keywords(Keyword.FLYING)

    keywordAbility(KeywordAbility.Protection(ProtectionScope.Color(Color.BLACK)))
    echo(ManaCost.parse("{3}{W}{W}"))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.PutOntoBattlefieldFromGraveyard(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/7/7/77d23045-905b-44cb-9af9-cc6ad717477d.jpg?1783946252"
        ruling("2021-06-18", "Your permanent's echo ability will trigger at the beginning of your upkeep if it entered the battlefield since the beginning of your last upkeep, or if you gained control of it since the beginning of your last upkeep.")
        ruling("2021-06-18", "Paying for echo is always optional. When the echo triggered ability resolves, if you can't pay the echo cost or choose not to, you sacrifice that permanent.")
    }
}
