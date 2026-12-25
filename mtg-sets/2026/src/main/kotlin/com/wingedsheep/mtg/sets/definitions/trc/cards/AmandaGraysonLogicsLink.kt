package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val AmandaGraysonLogicsLink = card("Amanda Grayson, Logic's Link") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Advisor"
    power = 2
    toughness = 3
    oracleText = "Affinity for Vulcans (This spell costs {1} less to cast for each Vulcan you control.)\n" +
        "Landfall — Whenever a land you control enters, put two +1/+1 counters on target creature you " +
        "control."

    keywordAbility(KeywordAbility.AffinityForSubtype(Subtype("Vulcan")))

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "77"
        artist = "Kevin Glint"
        flavorText = "\"Spock, you may not understand feelings, but as my son, you have them.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a07593d8-957d-4a85-9672-f3fabf576fd5.jpg?1793281218"
        ruling("2026-10-07", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined only by its mana cost, no matter what the total cost to cast the spell was.")
        ruling("2026-10-07", "A landfall ability triggers whenever a land you control enters for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.")
        ruling("2026-10-07", "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land.")
        ruling("2026-10-07", "Whenever a land you control enters, each landfall ability of permanents you control will trigger. You can put them on the stack in any order. The last ability you put on the stack will be the first one to resolve (as a result, you can have those abilities resolve in the order of your choosing).")
    }
}
