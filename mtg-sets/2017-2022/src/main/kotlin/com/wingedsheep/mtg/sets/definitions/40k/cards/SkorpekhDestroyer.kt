package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkorpekhDestroyer = card("Skorpekh Destroyer") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact Creature — Necron"
    power = 4
    toughness = 2
    oracleText = "Deathtouch\n" +
        "Hyperphase Threshers — Whenever an artifact you control enters, this creature gains first strike " +
        "until end of turn."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact.youControl()).enters()
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57★"
        artist = "Games Workshop"
        flavorText = "Nothing can override the hard-wired desire to kill that empowers these rage-driven Necrons."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49e9b104-413b-4d07-9eb8-b335510747ba.jpg?1783920907"
    }
}
