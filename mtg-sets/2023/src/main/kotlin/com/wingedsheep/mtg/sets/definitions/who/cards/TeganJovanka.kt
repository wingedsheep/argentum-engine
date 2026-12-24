package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TeganJovanka = card("Tegan Jovanka") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 2
    oracleText = "Brave Heart — Whenever you attack, target attacking historic creature gets +1/+1 and gains " +
        "indestructible until end of turn. (Artifacts, legendaries, and Sagas are historic.)\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    triggeredAbility {
        trigger = Triggers.you.attacks()
        val t = target(TargetFilter(GameObjectFilter.Creature.attacking() and GameObjectFilter.Historic))
        effect = Effects.ModifyStats(1, 1, t) then Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, t)
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28"
        artist = "Aurore Folny"
        flavorText = "\"You certainly know how to fly this crate, don't you?\""
        imageUri = "https://cards.scryfall.io/normal/front/3/6/361769b3-7e10-4e0f-b623-c00e2144463d.jpg?1783914675"
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
    }
}
