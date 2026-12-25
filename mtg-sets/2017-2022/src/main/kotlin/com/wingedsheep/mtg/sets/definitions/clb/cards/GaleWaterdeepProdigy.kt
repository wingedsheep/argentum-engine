package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GaleWaterdeepProdigy = card("Gale, Waterdeep Prodigy") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Human Wizard"
    power = 1
    toughness = 3
    oracleText = "Whenever you cast an instant or sorcery spell from your hand, you may cast up to one target card " +
        "of the other type from your graveyard. If a spell cast from your graveyard this way would be put " +
        "into your graveyard, exile it instead.\n" +
        "Choose a Background (You can have a Background as a second commander.)"

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Instant, requires = setOf(SpellCastPredicate.CastFromZone(Zone.HAND)))
        val t = target(TargetFilter((GameObjectFilter.Sorcery).ownedByYou(), zone = Zone.GRAVEYARD), optional = true)
        effect = Effects.May(Effects.Pipeline {
            val cards = gather(CardSource.Entity(t))
            run(Effects.CastFromCollection(cards, insteadOfGraveyard = AfterResolveDestination.EXILE))
        })
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Sorcery, requires = setOf(SpellCastPredicate.CastFromZone(Zone.HAND)))
        val t = target(TargetFilter((GameObjectFilter.Instant).ownedByYou(), zone = Zone.GRAVEYARD), optional = true)
        effect = Effects.May(Effects.Pipeline {
            val cards = gather(CardSource.Entity(t))
            run(Effects.CastFromCollection(cards, insteadOfGraveyard = AfterResolveDestination.EXILE))
        })
    }

    keywordAbility(KeywordAbility.chooseABackground())

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "72"
        artist = "Cristi Balanescu"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/67edf31f-ed67-4617-bf73-28a939a232a7.jpg?1783922788"
        ruling("2022-06-10", "An effect that checks whether you control your commander is satisfied if you control one or both of your two commanders.")
        ruling("2022-06-10", "If your Commander deck has two commanders, you can include only cards whose own color identities are also found in your commanders’ combined color identities.")
        ruling("2022-06-10", "You can choose two commanders that are the same color or colors.")
        ruling("2022-06-10", "Once the game begins, your two commanders are tracked separately. If you cast one, you won’t have to pay an additional {2} the first time you cast the other. A player loses the game after having been dealt 21 combat damage from any one of them, not from both of them combined (although your Background won’t usually be a creature anyway).")
        ruling("2022-06-10", "Both commanders start in the command zone, and the remaining 98 cards (or 58 cards in a Commander Draft game) of your deck are shuffled to become your library.")
        ruling("2022-06-10", "If something refers to your commander while you have two commanders, it refers to one of them of your choice. If you are instructed to perform an action on your commander (e.g. put it from the command zone into your hand due to Command Beacon), you choose one of your commanders at the time the effect happens.")
        ruling("2022-06-10", "If a card refers to a commander creature you own, a Background won't usually be counted or included for that effect. If another spell or ability causes your Background to become a creature, however, it will be included. Any effect that refers to your commander or a commander you own or control without specifying creature will apply to a Background that is your commander, as appropriate.")
        ruling("2022-06-10", "If your commander loses the choose a Background ability or stops being a Background during the game, as appropriate, it is still your commander.")
        ruling("2022-06-10", "If you control a Background that grants an ability to commander creatures you own, and you own more than one commander creature, each of them will have that ability.")
        ruling("2022-06-10", "Choose a Background is a variant of the partner ability. You may have two commanders if one of them is a legendary creature with the choose a background ability and the other is a legendary Background enchantment. Backgrounds and cards with choose a Background do not interact with cards which have any other partner ability.")
    }
}
