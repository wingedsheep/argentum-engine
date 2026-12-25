package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RyanSinclair = card("Ryan Sinclair") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human"
    power = 2
    toughness = 2
    oracleText = "Whenever Ryan attacks, exile cards from the top of your library until you exile a nonland card. " +
        "You may cast the exiled card without paying its mana cost if it's a spell with mana value less " +
        "than or equal to Ryan's power. Put the exiled cards not cast this way on the bottom of your " +
        "library in a random order.\n" +
        "Doctor's companion (You can have two commanders if the other is the Doctor.)"

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val (hit, cards) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(cards)
            val spell = chooseSpell(hit, filter = GameObjectFilter.Any.manaValueAtMostDynamic(DynamicAmounts.powerOf(EffectTarget.Self)))
            val cast = runStoringCollection { key -> Effects.CastFromCollectionWithoutPayingCost(spell, storeCastTo = key) }
            toLibraryBottom(exclude(cards, cast), order = CardOrder.Random)
        }
    }

    keywordAbility(KeywordAbility.doctorsCompanion())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "94"
        artist = "Kim Sokol"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42684d97-fce6-4a96-9c64-20e2cb382dca.jpg?1783914647"
        ruling("2023-10-13", "You cast the spell as part of the resolution of Ryan's triggered ability. You can't wait and cast the spell at a later time.")
        ruling("2023-10-13", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2023-10-13", "Although Doctor's companion is a new variant of the partner ability, the rules for partner have not otherwise changed. Notably, Time Lord Doctors and cards with Doctor's companion do not interact with cards which have another partner ability.")
        ruling("2023-10-13", "The Doctor's companion ability allows you to have two commanders if one has the ability and the other is a legendary creature that is a Time Lord Doctor and has no other creature types. Creatures with the changeling ability, for example, can't be a second commander this way.")
        ruling("2023-10-13", "You may pay optional additional costs to cast that spell, such as kicker costs. If it has any mandatory additional costs, you must pay those.")
        ruling("2023-10-13", "Once the game begins, your two commanders are tracked separately. If you cast one, you won't have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined.")
        ruling("2023-10-13", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders' combined color identities.")
        ruling("2023-10-13", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2023-10-13", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
    }
}
