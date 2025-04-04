
import React from "react";

function Options({
    selectedFood, setSelectedFood,
    selectedSport, setSelectedSport,
    selectedMovie, setSelectedMovie,
    selectedMusic, setSelectedMusic,
    selectedAnimal, setSelectedAnimal,
    selectedVacation, setSelectedVacation,
    selectedSeason, setSelectedSeason,
    selectedCar, setSelectedCar,
    selectedPet, setSelectedPet,
    selectedBeverage, setSelectedBeverage
}) {
    const bioOptions = [
        { name: "Favourite food type", options: ["Pizza", "Sushi", "Burger", "Pasta"] },
        { name: "Favourite sport", options: ["Football", "Basketball", "Tennis", "Volleyball"] },
        { name: "Favourite movie genre", options: ["Action", "Comedy", "Drama", "Horror"] },
        { name: "Favourite music genre", options: ["Pop", "Rock", "Jazz", "Electronic"] },
        { name: "Favourite animal", options: ["Dog", "Cat", "Horse", "Bird"] },
        { name: "Favourite vacation destination", options: ["Beach", "Mountain", "City", "Desert"] },
        { name: "Favourite season", options: ["Spring", "Summer", "Fall", "Winter"] },
        { name: "Favourite car brand", options: ["Toyota", "Honda", "Ford", "Chevrolet"] },
        { name: "Favourite pet", options: ["Dog", "Cat", "Hamster", "Rabbit"] },
        { name: "Favourite beverage", options: ["Coffee", "Tea", "Milk", "Water"] },
    ];
    const handleChange = (event) => {
        const { name, value } = event.target;

        switch (name) {
            case "Favourite food type":
                setSelectedFood(value);
                break;
            case "Favourite sport":
                setSelectedSport(value);
                break;
            case "Favourite movie genre":
                setSelectedMovie(value);
                break;
            case "Favourite music genre":
                setSelectedMusic(value);
                break;
            case "Favourite animal":
                setSelectedAnimal(value);
                break;
            case "Favourite vacation destination":
                setSelectedVacation(value);
                break;
            case "Favourite season":
                setSelectedSeason(value);
                break;
            case "Favourite car brand":
                setSelectedCar(value);
                break;
            case "Favourite pet":
                setSelectedPet(value);
                break;
            case "Favourite beverage":
                setSelectedBeverage(value);
                break;
            default:
                break;
        }
    };

    return (
        <>
            {bioOptions.map((option) => (
                <fieldset key={option.name}>
                    <legend>{option.name}</legend>
                    {option.options.map((opt, index) => (
                        <label key={index}>
                            <input
                                type="radio"
                                name={option.name}
                                value={opt}
                                onChange={handleChange}
                                checked={
                                    (option.name === "Favourite food type" && selectedFood === opt) ||
                                    (option.name === "Favourite sport" && selectedSport === opt) ||
                                    (option.name === "Favourite movie genre" && selectedMovie === opt) ||
                                    (option.name === "Favourite music genre" && selectedMusic === opt) ||
                                    (option.name === "Favourite animal" && selectedAnimal === opt) ||
                                    (option.name === "Favourite vacation destination" && selectedVacation === opt) ||
                                    (option.name === "Favourite season" && selectedSeason === opt) ||
                                    (option.name === "Favourite car brand" && selectedCar === opt) ||
                                    (option.name === "Favourite pet" && selectedPet === opt) ||
                                    (option.name === "Favourite beverage" && selectedBeverage === opt)
                                }
                            />
                            {opt}
                        </label>
                    ))}
                </fieldset>
            ))}
        </>
    );
}

export default Options;