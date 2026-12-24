package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IchTekikSalvageSplicer = card("Ich-Tekik, Salvage Splicer") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Phyrexian Human Artificer"
    power = 1
    toughness = 1
    oracleText = "When Ich-Tekik enters, create a 3/3 colorless Phyrexian Golem artifact creature token.\n" +
        "Whenever an artifact is put into a graveyard from the battlefield, put a +1/+1 counter on " +
        "Ich-Tekik and a +1/+1 counter on each Golem you control.\n" +
        "Partner (You can have two commanders if both have partner.)"

    keywordAbility(KeywordAbility.partner())

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 3, toughness = 3,
            creatureTypes = setOf("Phyrexian", "Golem"),
            artifactToken = true, count = 1,
            imageUri = "https://cards.scryfall.io/normal/front/4/6/46161339-7173-4265-9691-106be5536b2d.jpg?1783909748"
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Artifact).dies()
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Permanent.withSubtype("Golem").youControl())) {
                Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it)
            }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "233"
        artist = "Aleksi Briclot"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/0409a15a-7cf6-43e5-958c-d23da4304f29.jpg?1783928793"
        ruling("2020-11-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2020-11-10", "You can choose two commanders with partner that are the same color or colors. In Commander Draft, you can even choose two of the same commander with partner if you drafted them. If you do this, make sure you keep the number of times you've cast each from the command zone clear for \"commander tax\" purposes.")
        ruling("2020-11-10", "If Ich-Tekik leaves the battlefield before its middle ability resolves, you'll still put a +1/+1 counter on each Golem you control.")
        ruling("2020-11-10", "If your Commander deck has two commanders, you can only include cards whose own color identities are also found in your commanders' combined color identities. If Falthis and Kediss are your commanders, your deck may contain cards with black and/or red in their color identity, but not cards with green, white, or blue.")
        ruling("2020-11-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2020-11-10", "To have two commanders, both must have the partner ability as the game begins. Losing the ability during the game doesn't cause either to cease to be your commander.")
        ruling("2020-11-10", "Artifact tokens that are destroyed or otherwise die are put into the graveyard before ceasing to exist. They will cause Ich-Tekik's middle ability to trigger.")
        ruling("2020-11-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 damage from any one of them, not from both of them combined.")
        ruling("2020-11-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
    }
}
