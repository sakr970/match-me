function AboutMe({bio, setBio}){
    const handleBio = (event) => {
    event.preventDefault();
    setBio(event.target.value)
}
    return (
        <fieldset>
            <legend>About me</legend>
            <textarea value={bio} onChange={handleBio}></textarea>
        </fieldset>
    )
}
export default AboutMe