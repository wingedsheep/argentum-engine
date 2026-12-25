package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val HildibrandManderville = card("Hildibrand Manderville") {
    manaCost = "{1}{W}"
    colorIdentity = "WB"
    typeLine = "Legendary Creature — Human Detective"
    power = 2
    toughness = 2
    oracleText = "Creature tokens you control get +1/+1.\n" +
        "When Hildibrand Manderville dies, you may cast it from your graveyard as an Adventure until the " +
        "end of your next turn."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter(GameObjectFilter.Creature.youControl().token()))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.Pipeline {
            val card = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Any.sourceItself()))
            run(Effects.GrantMayPlayFromExile(card, MayPlayExpiry.UntilEndOfNextTurn, castFaceIndex = 0))
        }
    }

    adventure("Gentleman's Rise") {
        manaCost = "{2}{B}"
        typeLine = "Instant — Adventure"
        oracleText = "Create a 2/2 black Zombie creature token. (Then exile this card. You may cast the creature later from exile.)"
        spell {
            effect = Effects.CreateToken(
                power = 2, toughness = 2, creatureTypes = setOf("Zombie"), colors = setOf(Color.BLACK),
                imageUri = "https://cards.scryfall.io/normal/front/4/c/4cecd5c6-d6c8-4cd5-97a3-cddaf051af15.jpg?1783906142"
            )
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "AKAGI"
        imageUri = "https://cards.scryfall.io/normal/front/6/0/60aed76e-2265-471d-8e41-1d8605603b78.jpg?1783906347"
        ruling("2025-06-06", "If you cast an adventurer card as an Adventure, use only its alternative characteristics to determine whether it's legal to cast that spell. For example, if you control Traveling Chocobo (\"You may play lands and cast Bird spells from the top of your library.\") and Jidoor, Aristocratic Capital is on top of your library, you can play Jidoor, Aristocratic Capital, but you can't cast Overture.")
        ruling("2025-06-06", "If an effect instructs you to choose a card name, you may choose the alternative Adventure name. Consider only the alternative characteristics to determine whether that is an appropriate name to choose.")
        ruling("2025-06-06", "If an effect copies an Adventure spell, that copy is exiled as it resolves. It ceases to exist as a state-based action; it's not possible to play the copy as a permanent.")
        ruling("2025-06-06", "You must follow the normal timing permissions and restrictions for Gentleman's Rise when casting it with the permission of Hildibrand Manderville's triggered ability. You must pay its mana cost (or, if another effect allows, an alternative cost).")
        ruling("2025-06-06", "If an effect refers to a card, spell, or permanent that has an Adventure, it won't find an instant or sorcery spell on the stack that's been cast as an Adventure.")
        ruling("2025-06-06", "An adventurer card uses only its non-Adventure characteristics in every zone except the stack, as well as while on the stack if not cast as an Adventure. Ignore its alternative characteristics in those cases. For example, while it's in your graveyard, Jidoor, Aristocratic Capital is a colorless Town land card whose mana value is 0. It can't be the target of Sorceress's Schemes, which reads in part \"Return target instant or sorcery card from your graveyard or exiled card with flashback you own to your hand.\"")
        ruling("2025-06-06", "If a spell is cast as an Adventure, its controller exiles it instead of putting it into its owner's graveyard as it resolves. For as long as it remains exiled, that player may play it using its primary characteristics. If an Adventure spell leaves the stack in any way other than resolving (most likely by being countered or by failing to resolve because its targets have all become illegal), that card won't be exiled and the spell's controller won't be able to play that card from exile later.")
        ruling("2025-06-06", "When playing a card as an Adventure, use the alternative characteristics and ignore all of the card's normal characteristics. The resulting spell's color, mana cost, mana value, and so on are determined by only those alternative characteristics. If the spell leaves the stack, it immediately resumes using its normal characteristics.")
        ruling("2025-06-06", "An effect may refer to a card, spell, or permanent that \"has an Adventure.\" This refers to a card, spell, or permanent that has an adventurer card's set of alternative characteristics, even if they're not being used and even if that card was never cast as an Adventure.")
        ruling("2025-06-06", "If an adventurer card ends up in exile for any other reason than by exiling itself while resolving, it won't give you permission to play it with its primary characteristics.")
        ruling("2025-06-06", "You must still follow any timing restrictions and permissions for the card you play from exile. In the case of any of the five lands in this release, you'll be able to play it only during your main phase while the stack is empty and only if you have an available land play remaining.")
        ruling("2025-06-06", "Casting a card as an Adventure isn't casting it for an alternative cost. Effects that allow you to cast a spell for an alternative cost or without paying its mana cost may allow you to apply those to the Adventure.")
        ruling("2025-06-06", "If an object becomes a copy of an object that has an Adventure, the copy also has an Adventure. If it changes zones, it will either cease to exist (if it's a token) or cease to be a copy (if it's a nontoken permanent), and so you won't be able to cast it as an Adventure.")
    }
}
