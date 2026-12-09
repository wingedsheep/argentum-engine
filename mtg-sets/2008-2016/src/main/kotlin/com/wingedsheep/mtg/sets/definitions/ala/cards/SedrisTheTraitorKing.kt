package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearthAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Sedris, the Traitor King
 * {3}{U}{B}{R}
 * Legendary Creature — Zombie Warrior
 * 5/5
 *
 * Each creature card in your graveyard has unearth {2}{B}.
 *
 * The granted unearth is an activated ability of each creature card in your graveyard (not of
 * Sedris), composed exactly as on Mishra, Tamer of Mak Fawa.
 */
val SedrisTheTraitorKing = card("Sedris, the Traitor King") {
    manaCost = "{3}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Legendary Creature — Zombie Warrior"
    power = 5
    toughness = 5
    oracleText = "Each creature card in your graveyard has unearth {2}{B}. ({2}{B}: Return the card to the " +
        "battlefield. The creature gains haste. Exile it at the beginning of the next end step or if it would " +
        "leave the battlefield. Unearth only as a sorcery.)"

    staticAbility {
        ability = GrantActivatedAbility(
            unearthAbility(ManaCost.parse("{2}{B}")),
            GroupFilter(GameObjectFilter.Creature.ownedByYou()),
            recipientZone = Zone.GRAVEYARD,
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "193"
        artist = "Paul Bonner"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70206cff-9f54-4e27-982c-b0093a51d358.jpg?1783942539"
        ruling("2008-10-01", "If you activate a card's unearth ability but that card is removed from your graveyard before the ability resolves, that unearth ability will resolve and do nothing.")
        ruling("2008-10-01", "Activating a creature card's unearth ability isn't the same as casting the creature card. The unearth ability is put on the stack, but the creature card is not. Spells and abilities that interact with activated abilities (such as Stifle) will interact with unearth, but spells and abilities that interact with spells (such as Remove Soul) will not.")
        ruling("2008-10-01", "At the beginning of the end step, a creature returned to the battlefield with unearth is exiled. This is a delayed triggered ability, and it can be countered by effects such as Stifle or Voidslime that counter triggered abilities. If the ability is countered, the creature will stay on the battlefield and the delayed trigger won't trigger again. However, the replacement effect will still exile the creature when it eventually leaves the battlefield.")
        ruling("2008-10-01", "Unearth grants haste to the creature that's returned to the battlefield. However, neither of the \"exile\" abilities is granted to that creature. If that creature loses all its abilities, it will still be exiled at the beginning of the end step, and if it would leave the battlefield, it is still exiled instead.")
        ruling("2008-10-01", "If a creature returned to the battlefield with unearth would leave the battlefield for any reason, it's exiled instead — unless the spell or ability that's causing the creature to leave the battlefield is actually trying to exile it! In that case, it succeeds at exiling it. If it later returns the creature card to the battlefield (as Oblivion Ring or Flickerwisp might, for example), the creature card will return to the battlefield as a new object with no relation to its previous existence. The unearth effect will no longer apply to it.")
        ruling("2008-10-01", "Despite the appearance of the reminder text, the unearth abilities that Sedris grants are activated abilities of each individual creature card in your graveyard. They're not activated abilities of Sedris.")
        ruling("2008-10-01", "Sedris may cause a creature card in your graveyard to have multiple unearth abilities. (For example, a Fatestitcher in your graveyard would have unearth {U} and unearth {2}{B}.) You may activate either of those abilities.")
    }
}
