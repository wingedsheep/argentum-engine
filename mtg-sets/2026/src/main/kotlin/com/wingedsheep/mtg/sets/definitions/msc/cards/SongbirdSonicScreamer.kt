package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SongbirdSonicScreamer = card("Songbird, Sonic Screamer") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Villain"
    power = 2
    toughness = 1
    oracleText = "Lifelink (Damage dealt by this creature also causes you to gain that much life.)\n" +
        "Discard a card: Songbird gains flying until end of turn. (She can't be blocked except by " +
        "creatures with flying or reach.)"

    keywords(Keyword.LIFELINK)

    activatedAbility {
        cost = Costs.DiscardCard
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "762"
        artist = "Rhonda Libbey"
        flavorText = "\"Now, will you fellas stay down? Or are you begging for an encore?\""
        imageUri = "https://cards.scryfall.io/normal/front/2/b/2b327925-8a50-4fd7-9010-673f9a3e97ce.jpg?1783903025"
    }
}
