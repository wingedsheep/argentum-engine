package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val TlincalliHunter = card("Tlincalli Hunter") {
    manaCost = "{5}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Scorpion Scout"
    power = 7
    toughness = 7
    oracleText = "Trample\n" +
        "Once each turn, you may pay {0} rather than pay the mana cost for a creature spell you cast from " +
        "exile."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = MayCastWithoutPayingManaCost(
            controllerOnly = true, oncePerTurn = true, spellFilter = GameObjectFilter.Creature,
            fromZones = setOf(Zone.EXILE)
        )
    }

    adventure("Retrieve Prey") {
        manaCost = "{1}{G}"
        typeLine = "Sorcery — Adventure"
        oracleText = "Exile target creature card from your graveyard. Until the end of your next turn, you may cast that card. (Then exile this card. You may cast the creature later from exile.)"
        spell {
            target = TargetObject(filter = TargetFilter.CreatureInYourGraveyard, count = 1, minCount = 1)
            effect = Effects.Pipeline {
                val prey = moveTracked(gather(CardSource.ChosenTargets), CardDestination.ToZone(Zone.EXILE))
                run(Effects.GrantMayPlayFromExile(prey, MayPlayExpiry.UntilEndOfNextTurn))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "638"
        artist = "Helge C. Balzer"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d7ebbbf7-8ece-41ba-b9be-cbd62f0ca473.jpg?1783922527"
        ruling("2022-06-10", "You must pay all costs and follow all normal timing rules when casting a creature card from exile with Retrieve Prey. Normally, this means you may only cast that card during a main phase of your turn while the stack is empty.")
        ruling("2022-06-10", "Tlincalli Hunter's ability doesn't give you permission to cast any spells from exile. You'll need to find another way to do that, such as Retrieve Prey.")
        ruling("2022-06-10", "Casting a card as an Adventure isn’t casting it for an alternative cost. Effects that allow you to cast a spell for an alternative cost or without paying its mana cost may allow you to apply those to the Adventure.")
        ruling("2022-06-10", "If a spell is cast as an Adventure, its controller exiles it instead of putting it into its owner’s graveyard as it resolves. For as long as it remains exiled, that player may cast it as a permanent spell. If an Adventure spell leaves the stack in any way other than resolving (most likely by being countered or by failing to resolve because its targets have all become illegal), that card won’t be exiled and the spell’s controller won’t be able to cast it as a permanent later.")
        ruling("2022-06-10", "When casting a spell as an Adventure, use the alternative characteristics and ignore all of the card’s normal characteristics. The spell’s color, mana cost, mana value, and so on are determined by only those alternative characteristics. If the spell leaves the stack, it immediately resumes using its normal characteristics.")
        ruling("2022-06-10", "An adventurer card is a permanent card in every zone except the stack, as well as while on the stack if not cast as an Adventure. Ignore its alternative characteristics in those cases. For example, while it’s in your graveyard, Altar of Bhaal is an artifact card whose mana value is 2.")
        ruling("2022-06-10", "If you cast an adventurer card as an Adventure, use only its alternative characteristics to determine whether it’s legal to cast that spell.")
        ruling("2022-06-10", "If an adventurer card ends up in exile for any other reason than by exiling itself while resolving, it won’t give you permission to cast it as a permanent spell.")
        ruling("2022-06-10", "If an object becomes a copy of an object that has an Adventure, the copy also has an Adventure. If it changes zones, it will either cease to exist (if it’s a token) or cease to be a copy (if it’s a nontoken permanent), and so you won’t be able to cast it as an Adventure.")
        ruling("2022-06-10", "If an effect copies an Adventure spell, that copy is exiled as it resolves. It ceases to exist as a state-based action; it’s not possible to cast the copy from exile.")
        ruling("2022-06-10", "An effect may refer to a card, spell, or permanent that “has an Adventure.” This refers to a card, spell, or permanent that has an adventurer card’s set of alternative characteristics, even if they’re not being used and even if that card was never cast as an Adventure.")
        ruling("2022-06-10", "If an effect instructs you to choose a card name, you may choose the alternative Adventure name. Consider only the alternative characteristics to determine whether that is an appropriate name to choose.")
        ruling("2022-06-10", "You must still follow any relevant timing rules for the permanent spell you cast from exile. Normally, you’ll be able to cast it only during your main phase while the stack is empty.")
    }
}
