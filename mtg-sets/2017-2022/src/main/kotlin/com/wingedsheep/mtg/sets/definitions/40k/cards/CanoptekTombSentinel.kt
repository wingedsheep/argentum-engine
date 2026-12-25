package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.unearth
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CanoptekTombSentinel = card("Canoptek Tomb Sentinel") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Insect"
    power = 4
    toughness = 3
    oracleText = "Vigilance\n" +
        "Exile Cannon — When this creature enters from a graveyard, exile up to one target nonland " +
        "permanent.\n" +
        "Unearth {7} ({7}: Return this card from your graveyard to the battlefield. It gains haste. Exile " +
        "it at the beginning of the next end step or if it would leave the battlefield. Unearth only as a " +
        "sorcery.)"

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters(from = Zone.GRAVEYARD)
        val t = target(TargetFilter.NonlandPermanent, optional = true)
        effect = Effects.Exile(t)
    }

    unearth("{7}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "152★"
        artist = "Ivan Dedov"
        imageUri = "https://cards.scryfall.io/normal/front/0/2/02ed7f46-f58f-412a-8aa4-71f453ee3618.jpg?1783920823"
        ruling("2022-10-07", "Activating a permanent card's unearth ability isn't the same as casting it as a spell. The unearth ability is put on the stack, but the card is not. Spells and abilities that interact with activated abilities (such as Stifle) will interact with unearth, but spells and abilities that interact with spells (such as Cancel) will not.")
        ruling("2022-10-07", "If you activate a card's unearth ability but that card is removed from your graveyard before the ability resolves, that unearth ability will resolve and do nothing.")
        ruling("2022-10-07", "Unearth grants haste to the permanent that's returned to the battlefield. However, neither of the \"exile\" abilities is granted to that permanent. If that creature loses all its abilities, it will still be exiled at the beginning of the end step, and if it would leave the battlefield, it is still exiled instead.")
        ruling("2022-10-07", "At the beginning of the end step, a permanent returned to the battlefield with unearth is exiled. This is a delayed triggered ability, and it can be countered by effects that counter triggered abilities. If the ability is countered, the permanent will stay on the battlefield and the delayed trigger won't trigger again. However, the replacement effect will still exile it if it eventually leaves the battlefield.")
        ruling("2022-10-07", "If a permanent returned to the battlefield by an unearth ability would leave it for any reason, it's exiled instead—unless the spell or ability that's causing it to leave the battlefield is actually trying to exile it. In that case, the spell or ability succeeds at exiling the permanent. If the spell or ability later returns the card to the battlefield, it will return as a new object with no relation to its previous existence. The unearth effect will no longer apply to it.")
    }
}
