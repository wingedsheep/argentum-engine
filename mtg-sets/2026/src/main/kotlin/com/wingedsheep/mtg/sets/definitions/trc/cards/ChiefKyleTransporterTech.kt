package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ChiefKyleTransporterTech = card("Chief Kyle, Transporter Tech") {
    manaCost = "{2}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Artificer"
    power = 3
    toughness = 2
    oracleText = "Landfall — Whenever a land you control enters, exile up to one other target creature you control. " +
        "Return that card to the battlefield under its owner's control at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
        val t = target(TargetFilter.CreatureYouControl.other(), optional = true)
        effect = Patterns.Exile.exileUntilEndStep(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "87"
        artist = "Ariel Orea"
        flavorText = "\"Energizing.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a310a62-836b-4ed9-99b1-a09c9079ab43.jpg?1793281245"
        ruling("2026-10-07", "If a token is exiled this way, it will cease to exist and won't return to the battlefield.")
        ruling("2026-10-07", "Whenever a land you control enters, each landfall ability of permanents you control will trigger. You can put them on the stack in any order. The last ability you put on the stack will be the first one to resolve (as a result, you can have those abilities resolve in the order of your choosing).")
        ruling("2026-10-07", "A landfall ability triggers whenever a land you control enters for any reason. It triggers whenever you play a land, as well as whenever a spell or ability puts a land onto the battlefield under your control.")
        ruling("2026-10-07", "A landfall ability doesn't trigger if a permanent already on the battlefield becomes a land.")
        ruling("2026-10-07", "Auras attached to the exiled creature will be put into their owners' graveyards. Equipment attached to the exiled creature will become unattached and remain on the battlefield. Any counters on the exiled creature will cease to exist. Once the exiled creature returns, it's considered a new object with no relation to the object that it was.")
    }
}
