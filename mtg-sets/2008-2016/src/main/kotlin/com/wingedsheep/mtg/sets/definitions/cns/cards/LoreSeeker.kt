package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.Rarity

val LoreSeeker = card("Lore Seeker") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 2
    toughness = 2
    oracleText = "Reveal this card as you draft it. After you draft this card, you may add a booster pack to the draft. (Your next pick is from that booster pack. Pass it to the next player and it's drafted this draft round.)"

    draftAbility = DraftAbility.LORE_SEEKER

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Jason Felix"
        flavorText = "Each volume contains wonders."
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b8c78c8-b3fa-4a67-bf6c-cf708dedf42e.jpg?1783939368"
        ruling("2014-05-29", "If you use Agent of Acquisitions to draft a booster pack containing Lore Seeker, and you wish to add a booster pack to the draft, first draft each remaining card from the Lore Seeker booster pack. Then open the new booster pack. You may look at the cards in that pack, but you can't draft any cards from it. You'll pass the new booster pack as normal. That was very generous of you.")
        ruling("2014-05-29", "Adding a booster pack to a draft may cause some players to have more cards in their card pools than others. This is normal.")
        ruling("2014-05-29", "To add a booster pack to the draft, first pass the booster pack that contained Lore Seeker to the next player. Then open the new booster pack, draft a card, and pass the new booster pack in the same direction. Then you'll receive the booster pack you would've received had you not added a booster pack, and the draft round will continue. The added booster pack will last a few picks longer than the rest of the booster packs opened that draft round.")
        ruling("2014-05-29", "The booster pack can be from any Magic: The Gathering set, but you must provide it. Consult your co-conspirators for guidance.")
    }
}
