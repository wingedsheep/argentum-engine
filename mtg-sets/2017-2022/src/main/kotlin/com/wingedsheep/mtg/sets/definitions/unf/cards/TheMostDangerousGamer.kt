package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheMostDangerousGamer = card("The Most Dangerous Gamer") {
    manaCost = "{2}{B}{G}"
    colorIdentity = "BG"
    typeLine = "Legendary Creature — Human Gamer Guest"
    power = 2
    toughness = 2
    oracleText = "Deathtouch\n" +
        "Whenever The Most Dangerous Gamer enters or attacks, open an Attraction.\n" +
        "Whenever you open an Attraction, put a +1/+1 counter on The Most Dangerous Gamer.\n" +
        "Whenever you claim the prize of an Attraction, destroy target permanent."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.self.attacks())
        effect = Effects.OpenAttraction()
    }

    triggeredAbility {
        trigger = Triggers.you.opensAttraction()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.you.claimsPrize()
        effect = Effects.Destroy(target(TargetFilter.Permanent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "174"
        artist = "Aaron J. Riley"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a08b8ff8-13e4-46e7-b028-d055e4548f6a.jpg?1783920540"
        ruling("2022-10-07", "Only certain Attractions allow you to claim a prize. These will have the text “Prize —” on them.")
        ruling("2022-10-07", "Though this card is eternal, there is currently only one eternal Attraction which allows you to claim the prize: Pick-a-Beeble. If you want to take advantage of the last ability, it’s best if you’re playing an Un- game, unless you want an appropriate level of challenge for someone calling themselves The Most Dangerous Gamer.")
    }
}
