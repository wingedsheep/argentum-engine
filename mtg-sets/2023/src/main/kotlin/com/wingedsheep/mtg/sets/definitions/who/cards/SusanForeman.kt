package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.TimingRule

val SusanForeman = card("Susan Foreman") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Time Lord"
    power = 1
    toughness = 1
    oracleText = "If you would planeswalk, instead look at the top two cards of your planar deck, put one on the " +
        "bottom of your planar deck and the other on top, then planeswalk.\n" +
        "{T}: Add {G}.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "110"
        artist = "Wangjie Li"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/ad40ec4f-37e7-4e6d-b47b-8b13ea2c9157.jpg?1783914640"
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "If an effect instructs you to choose a creature type, you may choose Time Lord.")
        ruling("2023-10-13", "Neither \"Time\" nor \"Lord\" are creature types. Some older cards were printed with the subtype \"Lord,\" but all of those cards have updated Oracle card text that removed that type.")
        ruling("2023-10-13", "Unlike other creature types in Magic that are each only one word, the two words \"Time Lord\" represent a single creature subtype. Time Lord is the only two-word creature type.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
    }
}
